package pl.iterators.kebs.core.macros.internal

import hearth.MacroCommons
import hearth.std.StdExtensions
import pl.iterators.kebs.core.annotations.{fieldName, transientField}
import pl.iterators.kebs.core.valueclasses.{ValueClass, ValueClassLike}

import scala.annotation.nowarn
import scala.collection.mutable
import scala.reflect.NameTransformer

private[kebs] sealed trait EntryPointRole
private[kebs] object EntryPointRole {
  case object StepAside   extends EntryPointRole
  case object Record      extends EntryPointRole
  case object UseExisting extends EntryPointRole
  case object Derive      extends EntryPointRole

  // why an implicit entry point steps aside; the compiler says it only where one is called by name, or on Scala 2 with -Vimplicits
  def leftToLibrary(tpe: String): String =
    s"$tpe belongs to the standard library, pekko or akka, and kebs leaves their types to other instances: define or import one"
  def leftToInstance(tpe: String): String =
    s"$tpe has an instance already, and kebs leaves it to that one. The derive methods of the protocol derive another"
}

// what a derivation makes instances of; the name is printed, and part of the keys that cross macro expansions
private[kebs] abstract class TypeClass(val name: String)

// who asks for a derivation, and what becomes of an instance that the type has already
private[kebs] sealed abstract class RootKind(val isExplicit: Boolean, val prefersExisting: Boolean, val hidesExisting: Boolean)
private[kebs] object RootKind {
  case object Implicit extends RootKind(isExplicit = false, prefersExisting = false, hidesExisting = false)
  // an Encoder.AsObject request derives a type although it may have an Encoder, which nested uses of it prefer
  case object ImplicitBesideExisting extends RootKind(isExplicit = false, prefersExisting = true, hidesExisting = false)
  // nested uses go through another instance, if there is one
  case object Explicit extends RootKind(isExplicit = true, prefersExisting = true, hidesExisting = false)
  // defines an implicit of the type: the root's own instance takes its name
  case object ExplicitInImplicit extends RootKind(isExplicit = true, prefersExisting = false, hidesExisting = true)
}

// Derivation shared by the JSON modules; a backend generates the codec code. A root gives every type it needs, and that has
// no instance, a local implicit instance, and each of those derives one level: its fields are found by ordinary implicit
// search. So users' instances see derived and recursive types like any other, and nothing is derived inside a search.
private[kebs] trait JsonDerivationMacrosImpl extends CaseClassConstruction { this: MacroCommons & StdExtensions =>

  protected def withFreshSearch[A](search: => A): A = search

  protected def expansionOwner: AnyRef
  protected def isExpandedInside(owner: AnyRef): Boolean

  protected def implicitEntry[A](body: => A): A = JsonDerivationState.entering(isExpandedInside)(body)
  protected def explicitEntry[A](body: => A): A = JsonDerivationState.asRoot(body)

  // the keys of the JsonPlaceholders in an expression
  protected def placeholderKeys[A](expr: Expr[A]): Set[String]

  // whether an expression uses the implicit that the root's instance hides, and whether that one is of a type
  protected def mentionsHidden[A](expr: Expr[A]): Boolean = false
  protected def isHidden[A: Type]: Boolean                = false

  // an instance of a type class of two types, found by the first one: a ValueClassLike or an InstanceConverter, and the type it converts to
  final protected class Wrapping(val instance: UntypedExpr, val base: ??)

  protected def valueClassOf[A: Type]: Option[Wrapping]
  protected def converterOf[A: Type]: Option[Wrapping]

  // whether there is an EnumLike of a type, and a ValueEnumLike of it
  protected def isEnum[A: Type]: Boolean
  protected def isValueEnum[A: Type]: Boolean

  // the module's traits with the instances of enums and of value enums. With them named, an enum is left to them.
  protected def enumTraits: Option[(String, String)] = None

  // an enum without an instance: an error that says what to do about it
  protected def rejectEnum(message: String): Nothing = Environment.reportErrorAndAbort(message)

  // mixIn: the traits and what each makes of the enum; traits: only their names
  final protected class EnumOf(val kind: String, val mixIn: String, val traits: String)

  // what a type is, where the module has a trait for it that is not mixed in: its instance would have been found
  protected def asEnum[F: Type]: Option[EnumOf] = enumTraits.flatMap { case (enums, valueEnums) =>
    (isEnum[F], isValueEnum[F]) match {
      case (true, true) =>
        Some(new EnumOf("an enum", s"$enums to have its name or $valueEnums to have its value", s"$enums or $valueEnums"))
      case (true, false)  => Some(new EnumOf("an enum", s"$enums to have its name", enums))
      case (false, true)  => Some(new EnumOf("a value enum", s"$valueEnums to have its value", valueEnums))
      case (false, false) => None
    }
  }

  // the types of the instances that the methods made in an expression
  protected def madeBy[A](methods: Ignored, expr: Expr[A]): List[??] = Nil

  // implicit definitions a search passes over, as the compiler's symbols: hearth would describe every method of their owners
  final protected class Ignored(val symbols: List[Any]) {
    def ++(other: Ignored): Ignored = new Ignored(symbols ++ other.symbols)
    def isEmpty: Boolean            = symbols.isEmpty
  }
  protected val nothingIgnored: Ignored = new Ignored(Nil)

  // of A or its companion
  protected def methodsNamed[A: Type](names: Set[String]): Ignored
  protected def implicitsOf[A: Type]: Ignored
  protected def searchIgnoring[A: Type](ignored: Ignored): SummoningResult[A]

  // the compiler's own type, to recognise a type again
  protected def compilerType[A: Type]: AnyRef
  // the item of Option[Item], not of its subtypes
  protected def optionItemOf[A: Type]: Option[??]

  // tells types apart; hearth prints with syntax highlighting, and the same types are asked about again and again. On Scala 2
  // a type of the empty package is printed with it or without it, depending on where it was found.
  private val keys                     = new java.util.HashMap[AnyRef, String]
  private val emptyPackage             = "`?<empty>`?\\.".r
  protected def keyOf[A: Type]: String =
    keys.computeIfAbsent(compilerType[A], _ => emptyPackage.replaceAllIn(Type[A].plainPrint, ""))
  private def keyOf(tpe: ??): String = {
    import tpe.Underlying as A
    keyOf[A]
  }

  private var extensionsLoaded = false

  private def loadExtensions(): Unit = if (!extensionsLoaded) {
    Environment.loadStandardExtensions() match {
      case ExtensionLoadingResult.LoaderFailed(error) =>
        Environment.reportErrorAndAbort("Failed to load hearth's standard extensions: " + error.toString)
      case ExtensionLoadingResult.SomeFailed(_, errors) =>
        Environment.reportErrorAndAbort(
          "Failed to load hearth's standard extensions: " + errors.toNonEmptyVector.map(_._2).mkString("\n")
        )
      case _ =>
    }
    extensionsLoaded = true
  }

  private val names                       = new java.util.HashMap[AnyRef, String]
  protected def fullName[T: Type]: String = names.computeIfAbsent(compilerType[T], _ => Type.fqcn[T])

  def isStandardLibrary[T: Type]: Boolean = {
    val name = fullName[T]
    name.startsWith("scala.") || name.startsWith("java.") || name.startsWith("(")
  }

  // pekko-http marshals its own sealed types (Done, entities); with a codec of one, it would be sent as JSON instead
  protected def derivesPekkoHierarchies: Boolean = false

  private def isPekkoHierarchy[T: Type]: Boolean =
    Type.isSealed[T] && !Type.isCaseClass[T] && Set("org.apache.pekko.", "akka.").exists(fullName[T].startsWith)

  def isLeftToItsLibrary[T: Type]: Boolean = isStandardLibrary[T] || (isPekkoHierarchy[T] && !derivesPekkoHierarchies)

  private lazy val MapOf = Type.Ctor2.of[scala.collection.Map]

  private def reasonNotToDerive[T: Type]: String = {
    val name     = Type[T].plainPrint
    val isObject = Type.isCaseObject[T] || Type.isCaseVal[T]
    if (!isObject && !Type.isCaseClass[T] && !Type.isSealed[T])
      asEnum[T].fold(s"$name is not a case class or a sealed hierarchy") { enumOf =>
        s"$name is ${enumOf.kind}, and its instance comes from ${enumOf.traits}"
      }
    else if (isStandardLibrary[T]) s"$name belongs to the standard library"
    else if (isPekkoHierarchy[T]) s"$name belongs to ${if (fullName[T].startsWith("akka.")) "akka" else "pekko"}"
    else if (isObject) s"$name is an object, which is derived only as a case of a sealed hierarchy"
    else s"$name has no cases"
  }

  protected def rejectUnderivable[T: Type](instance: String): Nothing = rejectExplicit(instance, reasonNotToDerive[T])

  // asked for by name, so there may well be an instance
  private def rejectExplicit(instance: String, reason: String): Nothing = Environment.reportErrorAndAbort(
    s"Kebs cannot derive $instance: $reason. Use the instance in scope, if there is one, or define an implicit $instance"
  )

  // An expansion's searches share its scope, so a search made again finds the same, and so does one made while discovering,
  // unless an entry point recorded a type on the way: then the instance found has a placeholder. An instance is handed out
  // once (discovery only looks at its own), so that no code is in the result twice.
  private val searches = mutable.Map.empty[(String, List[Any]), SummoningResult[?]]

  private def search[A: Type](ignored: Ignored): SummoningResult[A] = {
    def searched  = JsonDerivationState.searching(expansionOwner)(withFreshSearch(searchIgnoring[A](ignored)))
    val key       = (keyOf[A], ignored.symbols)
    val recording = JsonDerivationState.isRecording
    val result    =
      if (recording) searched
      else
        searches.remove(key) match {
          case Some(earlier) => earlier.asInstanceOf[SummoningResult[A]]
          case None          => searched
        }
    result match {
      case SummoningResult.Found(instance) => if (recording && placeholderKeys(instance).isEmpty) searches.update(key, result)
      case SummoningResult.NotFound(_)     => searches.update(key, result)
      case _                               => if (!recording) searches.update(key, result)
    }
    result
  }

  private def found[A: Type](result: SummoningResult[A]): Option[Expr[A]] = result match {
    case SummoningResult.Found(instance) => Some(instance)
    case SummoningResult.NotFound(_)     => None
    case SummoningResult.Ambiguous(_)    => Environment.reportErrorAndAbort(s"Ambiguous instances of ${Type[A].plainPrint}")
    case SummoningResult.Diverging(_)    => Environment.reportErrorAndAbort(s"Diverging search for ${Type[A].plainPrint}")
  }

  protected def summonInstance[A: Type](ignored: Ignored): Option[Expr[A]] = found(search[A](ignored))

  // an implicit entry point that is tried inside a level's search has nothing to offer: what it could derive is local already
  // rejectsUnbuildable: off where an abort would only skip a candidate, and deriving reports it anyway
  protected def entryPointRole[T: Type](typeClass: TypeClass, stepsAsideForExisting: Boolean, rejectsUnbuildable: Boolean = true)(
      hasInstance: => Boolean
  ): EntryPointRole =
    entryPoint {
      def exists = JsonDerivationState.exists(s"${typeClass.name} ${keyOf[T]}")(hasInstance)
      if (JsonDerivationState.isDiscovering) {
        if (JsonDerivationState.isInsisting || !exists) EntryPointRole.Record
        else {
          JsonDerivationState.yieldToExisting()
          EntryPointRole.StepAside
        }
      } else if (JsonDerivationState.isSearching) EntryPointRole.StepAside
      else if (!exists) {
        if (rejectsUnbuildable) rejectUnbuildableValueClass[T]()
        EntryPointRole.Derive
      } else if (stepsAsideForExisting) EntryPointRole.StepAside
      else EntryPointRole.UseExisting
    }

  private def entryPoint[A](body: => A): A =
    JsonDerivationState.entryPoint(error => macroAborts(error.getClass.getName))(body)

  private val macroAborts = Set("scala.reflect.macros.runtime.AbortMacroException", "scala.quoted.runtime.StopMacroExpansion")

  private lazy val FieldNameType: Type[fieldName]           = Type.of[fieldName]
  private lazy val TransientFieldType: Type[transientField] = Type.of[transientField]

  final class JsonField(val param: Parameter, val index: Int) {
    val name: String            = param.name
    val tpe: ??                 = param.tpe
    val transient: Boolean      = param.hasAnnotationOfType[transientField](using TransientFieldType)
    val renamed: Option[String] = param.annotationsOfType[fieldName](using FieldNameType).headOption.map { annotation =>
      Annotations.decodedConstructorArguments(annotation).getOrElse(Nil) match {
        case List(Right(name: String)) => name
        case _                         => Environment.reportErrorAndAbort(s"@fieldName on ${param.name} needs a literal String argument")
      }
    }
    def default[A: Type]: Option[Expr[A]] = defaultOf[A](param)
  }

  // recursiveParts: the parts (fields or cases, by position) whose instances need this one, so that its values may nest endlessly
  final class LocalInstance(val typeClass: TypeClass, val tpe: ??, val isCollection: Boolean, recursive: => List[Int] = Nil) {
    lazy val recursiveParts: List[Int] = recursive
  }

  // rootIsImplicit: whether nested uses of the root's type go through its own local instance, the first one
  // refersToRoot: whether the root's type is among the types it needs, so that its instance must be in scope
  final class Needed(val instances: List[LocalInstance], val rootIsImplicit: Boolean, val refersToRoot: Boolean)

  final class LookUp(val exists: Boolean, derivable: => Boolean, val requests: List[(String, ??)], val usesHidden: Boolean) {
    def isDerivable: Boolean = derivable
  }

  trait Discoverable {
    def typeClass: TypeClass
    def lookUp[A: Type]: LookUp
    def parts[A: Type]: List[??]
    def isCollection[A: Type]: Boolean
    def isInline[A: Type]: Boolean
    def hides[A: Type]: Boolean
  }

  abstract class JsonDerivation[Codec[_]](val typeClass: TypeClass) extends Discoverable {
    // of the library's other type classes: a user's instance may need them too (a Format needs a Reads and a Writes)
    protected def siblings: List[Discoverable] = Nil
    protected def codecType[A: Type]: Type[Codec[A]]
    protected def entryPoints: Ignored
    // the library's own instances of generic types, where they would be ambiguous with a user's
    protected def libraryContainers: Ignored
    protected def libraryOptions: Ignored                 = libraryContainers
    protected def derivesFromStandardLibrary: Set[String] = Set.empty
    // the elements of a collection that the library's own instances are not used for, because next to local instances they
    // would also accept one of the elements' supertype
    protected def elementOf[F: Type]: Option[??]                                    = None
    protected def collectionCodec[F: Type, X: Type](codecs: Codecs): Expr[Codec[F]] = rejectMissing[F]
    protected def libraryCollections: Ignored                                       = nothingIgnored

    // a codec made of the codecs of other types: of a type that is written as another one, or of a standard type that the library
    // has no instance of
    final protected class Composite[F](val parts: List[??], val build: Codecs => Expr[Codec[F]])
    protected def composite[F: Type]: Option[Composite[F]] = None
    // whether an Option is written as something else
    protected def isConverted[F: Type]: Boolean = false
    // at their own types, not only as cases of a sealed hierarchy
    protected def derivesObjects: Boolean = true

    protected def singletonCodec[T: Type](value: Expr[T]): Expr[Codec[T]]
    // functions, so that everything else is made outside the code that uses the codecs, which is made of nested quotes
    protected def productCodec[T: Type](product: ProductShape[T]): Codecs => Expr[Codec[T]]
    // leaves of a sealed hierarchy (nested hierarchies flattened), by case name
    protected def sumCodec[T: Type](leaves: List[(String, ??)]): Codecs => Expr[Codec[T]]
    // the fields that are read and written
    protected def fieldsOf[T](product: ProductShape[T]): List[JsonField] = product.fields.filterNot(_.transient)
    // whose codecs productCodec uses
    protected def partsOf[T](product: ProductShape[T]): List[??] =
      fieldsOf(product).map(field => product.optionItem(field).getOrElse(field.tpe))

    // the code that writes the value of a field, which is an Option of A in one of the two cases
    protected trait FieldWriter {
      def field[A: Type](index: Expr[Int], value: Expr[A]): Expr[Unit]
      def option[A: Type](index: Expr[Int], value: Expr[Option[A]]): Expr[Unit]
    }

    final protected def writeFields[T: Type](product: ProductShape[T], obj: Expr[T])(writer: FieldWriter): Expr[Unit] =
      statements(fieldsOf(product).map { field =>
        val fieldType: ?? = field.tpe
        import fieldType.Underlying as A
        val index = Expr(field.index)
        val value = product.value[A](obj, field)
        product.optionItem(field) match {
          case Some(item) =>
            import item.Underlying as X
            writer.option[X](index, value.asInstanceOf[Expr[Option[X]]])
          case None => writer.field[A](index, value)
        }
      })

    private val derivable = mutable.Map.empty[String, Boolean]

    // a quote on Scala 3, unpickled at each use
    private val codecTypes                               = new java.util.HashMap[AnyRef, AnyRef]
    final protected def codecOf[A: Type]: Type[Codec[A]] =
      codecTypes.computeIfAbsent(compilerType[A], _ => codecType[A].asInstanceOf[AnyRef]).asInstanceOf[Type[Codec[A]]]

    final class Codecs(indices: Map[String, Int], made: Set[String], val local: Expr[LocalCodecs]) {
      // whether there is no instance of the type
      def isMade[F: Type]: Boolean       = made(keyOf[F])
      def indexOf[F: Type]: Int          = indices(keyOf[F])
      def apply[F: Type]: Expr[Codec[F]] = codecAt[Codec[F]](local, indexOf[F])(using codecOf[F])
    }

    // of a type that the discovery chose, which chooses an enum only where it is asked for by name
    final def oneLevel[T: Type]: Expr[Codec[T]] = JsonDerivationState.asRoot {
      loadExtensions()
      derivation[T](byName = true).orElse(composite[T].map(made(_, Type[T].plainPrint))).getOrElse(rejectMissing[T]).apply()
    }

    private def made[F: Type](composite: Composite[F], user: => String): () => Expr[Codec[F]] =
      () => withCodecs[F](composite.parts, _ => user)(composite.build)

    // made at each use, and local only where a user's instance needs one
    final def isInline[F: Type]: Boolean = isStandardLibrary[F] && composite[F].isDefined

    // userOf: what needs the instance of a part, for the error when there is none
    private def withCodecs[T: Type](parts: List[??], userOf: Int => String, areCases: Boolean = false)(
        build: Codecs => Expr[Codec[T]]
    ): Expr[Codec[T]] = {
      val distinct = parts.zipWithIndex.distinctBy { case (part, _) => keyOf(part) }
      val missing  = mutable.Set.empty[String]
      val creators = distinct.map { case (part, index) =>
        import part.Underlying as F
        implicit val CodecF: Type[Codec[F]] = codecOf[F]
        val instance                        = found(instanceAtLevelOf[F])
        if (instance.isEmpty) missing += keyOf[F]
        val ofObject = if (areCases) objectCodec[F] else None
        def user     = userOf(index)
        creator[Codec[F]](instance.orElse(ofObject.map(_.apply())).orElse(inlineCodec[F](user)).getOrElse(noInstance[F](Some(user))))
      }
      val indices = distinct.map { case (part, _) => keyOf(part) }.zipWithIndex.toMap
      withLocalCodecs[Codec[T]](creators)(local => build(new Codecs(indices, missing.toSet, local)))(using codecOf[T])
    }

    private def inlineCodec[F: Type](user: => String): Option[Expr[Codec[F]]] =
      if (isInline[F]) composite[F].map(composite => unlessInProgress[F, Expr[Codec[F]]]("")(made(composite, user).apply())) else None

    private var inProgress = Set.empty[String]

    // a type that is converted to itself would be followed endlessly
    final protected def unlessInProgress[F: Type, A](purpose: String)(body: => A): A = {
      val name = purpose + keyOf[F]
      if (inProgress(name)) Environment.reportErrorAndAbort(s"${Type[F].plainPrint} is converted to itself")
      inProgress += name
      try body
      finally inProgress -= name
    }

    final def isCollection[A: Type]: Boolean = elementOf[A].isDefined

    final def hides[A: Type]: Boolean = isHidden[Codec[A]](using codecOf[A])

    protected def rejectMissing[F: Type]: Nothing = noInstance[F](neededBy = None)

    private def noInstance[F: Type](neededBy: Option[String]): Nothing = {
      val instance  = codecOf[F].plainPrint
      val needed    = neededBy.fold("")(user => s", and $user needs it")
      val libraries = if (isPekkoHierarchy[F]) "the standard library, pekko and akka" else "the standard library"
      enumWithin[F] match {
        case Some(tpe) =>
          import tpe.Underlying as E
          val enumOf = asEnum[E].get
          val name   = Type[E].plainPrint
          val byName =
            if (isDerivableByName[E])
              s". Derived by name, $name is a sealed hierarchy, with a JSON object for every case."
            else ""
          rejectEnum(
            s"No $instance in scope$needed. $name is ${enumOf.kind}: mix in ${enumOf.mixIn} or import from an object that does, or define or import an implicit ${codecOf[E].plainPrint}$byName"
          )
        case None =>
          Environment.reportErrorAndAbort(
            s"No $instance in scope$needed. Kebs derives one only for case classes and sealed hierarchies outside $libraries: define or import an implicit $instance${orInside[F]}"
          )
      }
    }

    // the type itself, or the first of its type arguments that is one and has no instance
    private def enumWithin[F: Type]: Option[??] =
      if (asEnum[F].isDefined) Some(Type[F].as_??)
      else
        Type
          .typeArguments[F]
          .view
          .flatMap { argument =>
            import argument.Underlying as X
            instanceAtLevelOf[X] match {
              case SummoningResult.NotFound(_) => enumWithin[X]
              case _                           => None
            }
          }
          .headOption

    // of the keys of a map
    protected def keyTypeClass: Option[String] = None

    private def orInside[F: Type]: String = (Type[F], keyTypeClass) match {
      case (MapOf(key, value), Some(ofKeys)) =>
        import value.Underlying as V
        s", or what it lacks: $ofKeys[${key.Underlying.plainPrint}] for its keys or ${codecOf[V].plainPrint} for its values"
      case _ => if (Type.typeArguments[F].isEmpty) "" else ", or one for the type argument that has none"
    }

    protected def whyUnderivable[T: Type]: String =
      if (isCollection[T] && !isStandardLibrary[T]) s"${Type[T].plainPrint} is a collection, which is not written as an object"
      else reasonNotToDerive[T]

    final def recorded[A: Type]: Expr[Codec[A]] = entryPoint {
      if (!isDerivable[A] && !isInline[A]) rejectMissing[A]
      val key = s"${typeClass.name} ${keyOf[A]}"
      JsonDerivationState.request(JsonDerivationState.Request(typeClass.name, key, UntypedType.fromTyped[A].asInstanceOf[AnyRef]))
      placeholder[Codec[A]](key)(using codecOf[A])
    }

    // the instance of a collection is not one of an object, which a root is
    final def requireDerivable[T: Type](isExplicit: Boolean): Unit = {
      val derivable = if (isExplicit) isDerivableByName[T] else isDerivable[T]
      if (isCollection[T] || !derivable && !isInline[T]) {
        if (isExplicit) rejectExplicit(codecOf[T].plainPrint, whyUnderivable[T]) else rejectMissing[T]
      }
    }

    // the instances a root needs as local ones, its own first
    final def needed[T: Type](root: RootKind): Needed = JsonDerivationState.inOneScope {
      requireDerivable[T](isExplicit = root.isExplicit)
      val hidden    = if (root.hidesExisting) Some(Type[T].as_??) else None
      val discovery = new Discovery(Type[T].plainPrint, this :: siblings, hidden)
      discovery.derive[T](this)
      implicit val CodecT: Type[Codec[T]] = codecOf[T]
      val (result, requests)              =
        if (root.prefersExisting) JsonDerivationState.discovering(instanceOf[T])
        else (SummoningResult.NotFound(CodecT): SummoningResult[Codec[T]], new JsonDerivationState.Requests)
      val exists = found(result).isDefined
      if (exists) requestedBy(result, requests).foreach(discovery.visit)
      new Needed(discovery.instances, rootIsImplicit = !exists, discovery.refersToRoot)
    }

    // the instances that a root needs as local ones when it has an instance itself
    final def neededBeside[T: Type](ignored: Ignored): Needed = JsonDerivationState.inOneScope {
      implicit val CodecT: Type[Codec[T]] = codecOf[T]
      val discovery                       = new Discovery(Type[T].plainPrint, this :: siblings, hidden = None)
      val (result, requests)              = JsonDerivationState.discovering(search[Codec[T]](ignored))
      requestedBy(result, requests).foreach(discovery.visit)
      new Needed(discovery.instances, rootIsImplicit = true, refersToRoot = true)
    }

    // not those of candidates that were tried on the way
    private def requestedBy[A](result: SummoningResult[A], requests: JsonDerivationState.Requests): List[(String, ??)] = {
      def typed(request: JsonDerivationState.Request): (String, ??) = request.typeClass -> request.tpe.asInstanceOf[UntypedType].as_??
      result match {
        case SummoningResult.Found(instance) =>
          requests.toList.filter(request => placeholderKeys(instance).contains(request.key)).map(typed) ++
          madeBy(libraryCollections, instance).map(typeClass.name -> _)
        case _ => requests.toList.map(typed)
      }
    }

    final def lookUp[A: Type]: LookUp = {
      implicit val CodecA: Type[Codec[A]] = codecOf[A]
      val (result, requests)              = JsonDerivationState.discovering(instanceOf[A])
      val requested                       = requestedBy(result, requests)
      lazy val derivable                  = isDerivable[A]
      val exists                          = result match {
        case SummoningResult.Found(_) => true
        case _                        => derivable && found(result).isDefined
      }
      val needsItself = requested.exists { case (of, tpe) => of == typeClass.name && tpe.Underlying =:= Type[A] }
      if ((!exists || needsItself) && derivable && !isCollection[A] && composite[A].isEmpty) {
        rejectFlat[A]()
        if (!exists && requests.yielded) rejectUnusable[A]()
      }
      val usesHidden = result match {
        case SummoningResult.Found(instance) => mentionsHidden(instance)
        case _                               => false
      }
      new LookUp(exists, derivable, requested, usesHidden)
    }

    // found neither way, or only through itself: deriving it as an object would change its shape
    private def rejectFlat[A: Type](): Unit =
      for (caseClass <- CaseClass.parse[A].toOption) new ProductShape[A](caseClass).fields match {
        case List(field) =>
          val fieldType: ?? = field.tpe
          import fieldType.Underlying as F
          implicit val Rep: Type[ValueClassLike[A, F]] = Type.of[ValueClassLike[A, F]]
          if (summonInstance[ValueClassLike[A, F]](nothingIgnored).isDefined)
            Environment.reportErrorAndAbort(
              s"${Type[A].plainPrint} is written as its only field, and there is no ${codecOf[F].plainPrint} without one of ${Type[A].plainPrint}"
            )
          else rejectUnbuildableMarked[A](caseClass, field.param, hasValueClassLike = false)
        case _ => ()
      }

    private def rejectUnusable[A: Type](): Unit = {
      implicit val CodecA: Type[Codec[A]] = codecOf[A]
      JsonDerivationState.discovering(JsonDerivationState.insistingOn(search[Codec[A]](entryPoints)))._1 match {
        case SummoningResult.Found(_) =>
          Environment.reportErrorAndAbort(
            s"There is a ${CodecA.plainPrint}, but what it needs is in scope only as ${typeClass.name}, not as the more specific type class that it asks for. Let it ask for ${typeClass.name}"
          )
        case _ => ()
      }
    }

    final def parts[A: Type]: List[??] =
      if (composite[A].isDefined) composite[A].toList.flatMap(_.parts)
      else if (Expr.singletonOf[A].isDefined) Nil
      else
        CaseClass.parse[A].toOption match {
          case Some(caseClass) => fieldsOf(new ProductShape[A](caseClass)).map(_.tpe)
          case None            => elementOf[A].map(List(_)).orElse(leavesOf[A].map(_.map(_._2))).getOrElse(Nil)
        }

    // a user's instance first: next to the library's own for the same container it would be ambiguous
    private def instanceOf[A: Type]: SummoningResult[Codec[A]] = {
      implicit val CodecA: Type[Codec[A]] = codecOf[A]
      if (isCollection[A]) search[Codec[A]](entryPoints ++ libraryContainers)
      else if (Type.typeArguments[A].isEmpty || libraryContainers.isEmpty) search[Codec[A]](entryPoints)
      else
        search[Codec[A]](entryPoints ++ libraryContainers) match {
          case SummoningResult.NotFound(_) => search[Codec[A]](entryPoints)
          case result                      => result
        }
    }

    // a collection without a local instance is the library's after all
    private def instanceAtLevelOf[A: Type]: SummoningResult[Codec[A]] = {
      implicit val CodecA: Type[Codec[A]] = codecOf[A]
      instanceOf[A] match {
        case SummoningResult.NotFound(_) if isCollection[A] => search[Codec[A]](entryPoints)
        case result                                         => result
      }
    }

    // whether a type without an instance gets a derived one, where it is not the type that is asked for by name
    final def isDerivable[A: Type]: Boolean = derivable.getOrElseUpdate(keyOf[A], derivation[A](byName = false).isDefined)

    // also an enum that is left to its trait: an entry point that could step aside takes it on, so that the error says why
    final def isDerivableByName[A: Type]: Boolean = derivation[A](byName = true).isDefined

    // standard library sums and tuples have the library's own codecs; deriving them would silently change their shape
    private def derivation[F: Type](byName: Boolean): Option[() => Expr[Codec[F]]] =
      elementOf[F] match {
        case Some(element) =>
          import element.Underlying as X
          Some(() => withCodecs[F](List(element), _ => Type[F].plainPrint)(codecs => collectionCodec[F, X](codecs)))
        case None => (if (isInline[F]) None else composite[F].map(made(_, Type[F].plainPrint))).orElse(ownDerivation[F](byName))
      }

    // An enum is a sealed hierarchy too, and derived as one it is an object for every case. A protocol without the enum
    // trait would write that without a word, so there it has no instance, unless it is the type that is asked for by name.
    private def ownDerivation[F: Type](byName: Boolean): Option[() => Expr[Codec[F]]] =
      if (isLeftToItsLibrary[F] && !derivesFromStandardLibrary(fullName[F])) None
      else if (!derivesObjects && Expr.singletonOf[F].isDefined) None
      else
        objectCodec[F]
          .orElse(CaseClass.parse[F].toOption.map { caseClass => () =>
            val product                     = new ProductShape[F](caseClass)
            def fieldAt(index: Int): String = s"the field ${fieldsOf(product)(index).name} of ${Type[F].plainPrint}"
            withCodecs[F](partsOf(product), fieldAt)(productCodec[F](product))
          })
          .orElse(leavesOf[F].filter(_ => byName || asEnum[F].isEmpty).map { leaves => () =>
            def caseAt(index: Int): String = s"the case ${leaves(index)._1} of ${Type[F].plainPrint}"
            withCodecs[F](leaves.map(_._2), caseAt, areCases = true)(sumCodec[F](leaves))
          })

    private def objectCodec[F: Type]: Option[() => Expr[Codec[F]]] =
      Expr.singletonOf[F].map(value => () => singletonCodec[F](value))

    // nested sealed hierarchies are flattened to their leaves
    private def leavesOf[F: Type]: Option[List[(String, ??)]] =
      if (!Type.isSealed[F] || Type.isCaseClass[F]) None
      else
        Type
          .directChildrenList[F]
          .map(_.flatMap { case (name, child) =>
            import child.Underlying as C
            if (Expr.singletonOf[C].isEmpty && !Type.isCaseClass[C] && Type.isSealed[C])
              leavesOf[C].getOrElse(Nil).map { case (leafName, leaf) =>
                import leaf.Underlying as L
                leafName -> Type[L].as_??
              }
            else List(NameTransformer.decode(name) -> Type[C].as_??)
          })
          .filter(_.nonEmpty)
          .map(_.distinctBy(leaf => keyOf(leaf._2)))

    final class ProductShape[T: Type](val caseClass: CaseClass[T]) {
      private val productType: Type[T] = Type[T]
      val fields: List[JsonField]      = parameters(caseClass).zipWithIndex.map { case (param, index) =>
        new JsonField(param, index)
      }
      fields.find(field => field.transient && !field.param.hasDefault).foreach { field =>
        Environment.reportErrorAndAbort(s"@transientField ${field.name} of ${Type[T].plainPrint} needs a default value")
      }

      // Option semantics (missing reads as None, None omitted) unless there is a codec of the Option type itself
      def optionItem(field: JsonField): Option[??] = optionItems.get(field.index)

      private lazy val optionItems: Map[Int, ??] = fields.flatMap { field =>
        val fieldType: ?? = field.tpe
        import fieldType.Underlying as A
        optionItemOf[A]
          .filter { _ =>
            implicit val CodecA: Type[Codec[A]] = codecOf[A]
            summonInstance[Codec[A]](entryPoints ++ libraryOptions).isEmpty && !isConverted[A]
          }
          .map(field.index -> _)
      }.toMap

      // hearth makes the values of all fields at once
      private var valuesAt: Option[(Expr[T], Map[String, Expr_??])] = None
      private def fieldValues(obj: Expr[T]): Map[String, Expr_??]   = valuesAt match {
        case Some((at, values)) if at.asInstanceOf[AnyRef] eq obj.asInstanceOf[AnyRef] => values
        case _                                                                         =>
          val values = caseClass.caseFieldValuesAt(obj).toMap
          valuesAt = Some((obj, values))
          values
      }

      def value[A: Type](obj: Expr[T], field: JsonField): Expr[A] =
        fieldValues(obj).get(field.name).map(_.value.asInstanceOf[Expr[A]]).getOrElse {
          // a field not accessible at the call site
          implicit val T: Type[T] = productType
          val index               = Expr(field.index)
          Expr.quote(Expr.splice(obj).asInstanceOf[Product].productElement(Expr.splice(index)).asInstanceOf[A])
        }

      def constructFrom(values: Expr[Array[Any]]): Expr[T] = construct(fields.map { field =>
        val fieldType: ?? = field.tpe
        import fieldType.Underlying as A
        val index = Expr(field.index)
        Expr.quote(JsonDerivationRuntime.value[A](Expr.splice(values), Expr.splice(index))).as_??
      })

      def construct(arguments: List[Expr_??]): Expr[T] =
        constructed(caseClass, fields.map(_.name).zip(arguments)).getOrElse(rejectUnbuildable[T](codecOf[T].plainPrint))
    }
  }

  // made for every field or case; built directly, as hearth's cross-quotes unpickle a quote at each use on Scala 3
  protected def codecAt[C: Type](local: Expr[LocalCodecs], index: Int): Expr[C]
  protected def listOf[A: Type](parts: List[Expr[A]]): Expr[List[A]]
  protected def statements(parts: List[Expr[Unit]]): Expr[Unit]

  private def creator[C: Type](instance: Expr[C]): Expr[() => Any] = Expr.quote((() => Expr.splice(instance)): (() => Any))

  private def withLocalCodecs[C: Type](creators: List[Expr[() => Any]])(build: Expr[LocalCodecs] => Expr[C]): Expr[C] =
    if (creators.isEmpty) build(Expr.quote(null.asInstanceOf[LocalCodecs]))
    else {
      implicit val Creator: Type[() => Any] = Type.of[() => Any]
      val list                              = listOf(creators)
      Expr.quote {
        val codecs = LocalCodecs(Expr.splice(list))
        Expr.splice(build(Expr.quote(codecs)))
      }
    }

  // of the fields, and those that annotations give them
  protected def fieldNames(fields: List[JsonField]): (Expr[List[String]], Expr[List[Option[String]]]) = {
    implicit val StringType: Type[String]                   = Type.of[String]
    implicit val OptionStringType: Type[Option[String]]     = Type.of[Option[String]]
    implicit val ListStringType: Type[List[String]]         = Type.of[List[String]]
    implicit val ListOptionType: Type[List[Option[String]]] = Type.of[List[Option[String]]]
    (Expr(fields.map(_.name)), Expr(fields.map(_.renamed)))
  }

  protected def caseNames(leaves: List[(String, ??)]): Expr[List[String]] = {
    implicit val StringType: Type[String]           = Type.of[String]
    implicit val ListStringType: Type[List[String]] = Type.of[List[String]]
    Expr(leaves.map(_._1))
  }

  // whether a value is of a case, by the order of the cases, which is also that of their codecs
  protected def caseTests(leaves: List[(String, ??)]): Expr[List[Any => Boolean]] = {
    implicit val Test: Type[Any => Boolean] = Type.of[Any => Boolean]
    listOf(leaves.map { case (_, leaf) =>
      import leaf.Underlying as C
      caseTest[C]
    })
  }

  // C is the concrete leaf type in the expansion; only this macro's own source sees it abstract. Its class is what tells the
  // cases apart: type arguments of a generic case (Left[String, Int]) cannot be checked, and must not warn in users' code.
  @nowarn("msg=is unchecked since it is eliminated by erasure")
  private def caseTest[C: Type]: Expr[Any => Boolean] = Expr.quote((value: Any) => value.isInstanceOf[C @unchecked])

  private def placeholder[A: Type](key: String): Expr[A] = {
    val keyExpr = Expr(key)
    Expr.quote(JsonPlaceholder[A](Expr.splice(keyExpr)))
  }

  // Types are walked, not only searched for: before the local instances exist, the search for a recursive container may fail.
  final private class Discovery(root: => String, derivations: List[Discoverable], hidden: Option[??]) {
    private val seen     = mutable.Set.empty[(TypeClass, String, Boolean)]
    private val locals   = mutable.ListBuffer.empty[LocalInstance]
    private var rootType = Option.empty[String]
    var refersToRoot     = false

    // the types whose instances each type's instance needs, and the parts of the local ones
    private val needs                                   = mutable.Map.empty[String, mutable.Set[String]]
    private val partKeys                                = mutable.Map.empty[String, List[String]]
    private def need(of: String, types: List[??]): Unit = needs.getOrElseUpdate(of, mutable.Set.empty) ++= types.map(keyOf(_))

    def instances: List[LocalInstance] = locals.toList.map { local =>
      val key = keyOf(local.tpe)
      new LocalInstance(
        local.typeClass,
        local.tpe,
        local.isCollection,
        partKeys(key).zipWithIndex.collect {
          case (part, index) if cycles.get(part) == cycles.get(key) => index
        }
      )
    }

    // a part of a local instance needs it back exactly when both are in one cycle, as the instance needs the part
    private lazy val cycles: Map[String, Int] = Cycles(needs.view.mapValues(_.toList).toMap)

    def derive[A: Type](derivation: Discoverable): Unit = {
      if (rootType.isEmpty) rootType = Some(keyOf[A])
      seen ++= List(true, false).map((derivation.typeClass, keyOf[A], _))
      locals += new LocalInstance(derivation.typeClass, Type[A].as_??, derivation.isCollection[A])
      val parts = derivation.parts[A]
      partKeys(keyOf[A]) = parts.map(keyOf(_))
      need(keyOf[A], parts)
      parts.foreach(visit(derivation, _))
    }

    def visit(request: (String, ??)): Unit =
      derivations.find(_.typeClass.name == request._1).foreach(visit(_, request._2, requested = true))

    private def visit(derivation: Discoverable, tpe: ??, requested: Boolean = false): Unit = {
      import tpe.Underlying as A
      if (rootType.contains(keyOf[A])) refersToRoot = true
      val isWanted = requested && isStandardLibrary[A]
      if ((isWanted || mayNeedInstance[A]) && seen.add((derivation.typeClass, keyOf[A], isWanted))) {
        if (nesting[A] > MaxNesting)
          Environment.reportErrorAndAbort(s"$root refers to ever larger types (${Type[A].plainPrint.take(80)}...)")
        if (hidden.exists(_.Underlying =:= Type[A])) derive[A](derivation)
        else {
          val lookUp        = derivation.lookUp[A]
          lazy val isInline = derivation.isInline[A]
          if (!lookUp.exists && (lookUp.isDerivable || isWanted && isInline)) derive[A](derivation)
          else {
            need(keyOf[A], lookUp.requests.map(_._2))
            lookUp.requests.foreach(visit)
            if (lookUp.usesHidden) for (tpe <- hidden) {
              import tpe.Underlying as T
              derivations.filter(_.hides[T]).foreach(visit(_, tpe))
            }
            if (!lookUp.exists) {
              val parts = if (isInline) derivation.parts[A] else Type.typeArguments[A]
              need(keyOf[A], parts)
              parts.foreach(visit(derivation, _))
            }
          }
        }
      }
    }
  }

  private def mayNeedInstance[A: Type]: Boolean = !isStandardLibrary[A] || Type.typeArguments[A].nonEmpty

  private def nesting[A: Type]: Int = Type.typeArguments[A].foldLeft(0) { (deepest, tpe) =>
    import tpe.Underlying as X
    deepest.max(1 + nesting[X])
  }

  // a type that contains an ever larger application of itself would be walked endlessly
  private val MaxNesting = 12

  private def parameters[F: Type](caseClass: CaseClass[F]): List[Parameter] =
    caseClass.primaryConstructor.parameters match {
      case single :: Nil => single.values.toList
      case Nil           => Nil
      case lists         =>
        Environment.reportErrorAndAbort(s"kebs derives case classes with one parameter list; ${Type[F].plainPrint} has ${lists.size}")
    }

  private def defaultOf[A: Type](param: Parameter): Option[Expr[A]] =
    param.defaultValue.filter(_.isAvailable(AtCallSite)).flatMap { method =>
      type EitherString[X] = Either[String, X]
      method
        .foldF[EitherString](
          onInstance = _ => Left("needs an instance"),
          onTypes = _ => Right(Map.empty),
          onValues = _ => Right(Map.empty)
        )
        .flatten
        .toOption
        .map(_.value.asInstanceOf[Expr[A]])
    }

  // companion apply first, so that validating/normalising applys are honoured
  private def constructed[F: Type](caseClass: CaseClass[F], fields: List[(String, Expr_??)]): Option[Expr[F]] =
    viaCompanionApply[F](fields)
      .orElse(viaConstructor[F](caseClass, fields))
      .orElse(viaOverloadedApply[F](fields))

  private def rejectUnbuildableValueClass[A: Type](): Unit =
    for (caseClass <- CaseClass.parse[A].toOption)
      caseClass.primaryConstructor.parameters match {
        case List(single) if single.size == 1 =>
          rejectUnbuildableMarked[A](caseClass, single.values.head, hasValueClassLike = valueClassOf[A].isDefined)
        case _ => ()
      }

  // a value class that cannot be built here: derived as an object instead, it would change shape
  private def rejectUnbuildableMarked[A: Type](caseClass: CaseClass[A], field: Parameter, hasValueClassLike: => Boolean): Unit = {
    val fieldType: ?? = field.tpe
    import fieldType.Underlying as F
    implicit val Marked: Type[ValueClass[A]] = Type.of[ValueClass[A]]
    val probe                                = List(field.name -> Expr.quote(null.asInstanceOf[F]).as_??)
    if (constructed(caseClass, probe).isEmpty && summonInstance[ValueClass[A]](nothingIgnored).isDefined && !hasValueClassLike)
      rejectUnbuildable[A](Type.of[ValueClassLike[A, F]].plainPrint)
  }
}
