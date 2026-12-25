package pl.iterators.kebs.scalacheck.internal

import hearth.MacroCommons
import hearth.std.StdExtensions
import org.scalacheck.Arbitrary
import pl.iterators.kebs.core.macros.internal.{EntryPointRole, JsonDerivationMacrosImpl, RootKind, TypeClass}
import pl.iterators.kebs.scalacheck.ScalacheckInstancesSupport

private[scalacheck] case object ArbitraryTypeClass extends TypeClass("Arbitrary")

// the JSON modules' derivation, with Arbitrary instances as the codecs
private[scalacheck] trait ArbitraryMacrosImpl extends JsonDerivationMacrosImpl { this: MacroCommons & StdExtensions =>

  private lazy val derivationEntryPoints = methodsNamed(Set("kebsAutoArbitrary"))(using Type.of[ScalacheckInstancesSupport])

  // pekko's sealed types are left to pekko-http's marshalling, which has nothing to do with generating them
  override protected def derivesPekkoHierarchies: Boolean = true

  def isDerived[T: Type]: Boolean = !isLeftToItsLibrary[T] || StandardLibrary.derived(fullName[T])

  // a type that cannot be built is reported when it is derived; on Scala 3 an abort here would only skip this candidate
  def arbitraryRole[T: Type]: EntryPointRole = {
    implicit val ArbitraryT: Type[Arbitrary[T]] = Type.of[Arbitrary[T]]
    entryPointRole[T](ArbitraryTypeClass, stepsAsideForExisting = true, rejectsUnbuildable = false)(
      summonInstance[Arbitrary[T]](derivationEntryPoints).isDefined
    )
  }

  def neededArbitraries[T: Type]: Needed                                = new ArbitraryDerivation(Nil).needed[T](RootKind.Implicit)
  def recordedArbitrary[T: Type]: Expr[Arbitrary[T]]                    = new ArbitraryDerivation(Nil).recorded[T]
  def arbitraryLevel[T: Type](recursive: List[Int]): Expr[Arbitrary[T]] = new ArbitraryDerivation(recursive).oneLevel[T]

  // recursive: the parts of this level's type that lead back to it
  final private class ArbitraryDerivation(recursive: List[Int]) extends JsonDerivation[Arbitrary](ArbitraryTypeClass) {
    protected def codecType[A: Type]: Type[Arbitrary[A]]           = Type.of[Arbitrary[A]]
    protected def entryPoints: Ignored                             = derivationEntryPoints
    protected def libraryContainers: Ignored                       = nothingIgnored
    override protected def derivesFromStandardLibrary: Set[String] = StandardLibrary.derived

    // all of them: annotations of the JSON modules do not apply
    override protected def fieldsOf[T](product: ProductShape[T]): List[JsonField] = product.fields
    override protected def partsOf[T](product: ProductShape[T]): List[??]         = product.fields.map(partOf)

    // an Option that leads back to the type is generated here: ScalaCheck's is Some nine times in ten at any size
    private def recursiveOption(field: JsonField): Option[??] =
      if (!recursive.contains(field.index)) None
      else {
        val fieldType: ?? = field.tpe
        import fieldType.Underlying as A
        optionItemOf[A]
      }

    private def partOf(field: JsonField): ?? = recursiveOption(field).getOrElse(field.tpe)

    // A collection's elements are each generated at its size, so a field that leads back through one (a generic type) is
    // generated at a third of the size, another one at half: a tree of lists then has hundreds of nodes at size 100.
    private def divisorOf(field: JsonField): Int =
      if (!recursive.contains(field.index) || recursiveOption(field).isDefined) 1
      else {
        val fieldType: ?? = field.tpe
        import fieldType.Underlying as A
        if (Type.typeArguments[A].nonEmpty) 3 else 2
      }

    private implicit val IntType: Type[Int]           = Type.of[Int]
    private implicit val ListIntType: Type[List[Int]] = Type.of[List[Int]]

    protected def singletonCodec[T: Type](value: Expr[T]): Expr[Arbitrary[T]] =
      Expr.quote(ArbitraryDerivationRuntime.singleton[T](Expr.splice(value)))

    protected def productCodec[T: Type](product: ProductShape[T]): Codecs => Expr[Arbitrary[T]] = {
      val divisors = Expr(product.fields.map(divisorOf))
      val options  = Expr(product.fields.filter(recursiveOption(_).isDefined).map(_.index))
      codecs => {
        val fieldCodecs = Expr(product.fields.map { field =>
          val part: ?? = partOf(field)
          import part.Underlying as A
          codecs.indexOf[A]
        })
        Expr.quote {
          ArbitraryDerivationRuntime.product[T](
            Expr.splice(fieldCodecs),
            Expr.splice(divisors),
            Expr.splice(options),
            Expr.splice(codecs.local)
          )((values: ArbitraryDerivationRuntime.Values) => Expr.splice(construct(product, Expr.quote(values))))
        }
      }
    }

    private def construct[T: Type](product: ProductShape[T], values: Expr[ArbitraryDerivationRuntime.Values]): Expr[T] =
      product.construct(product.fields.map { field =>
        val fieldType: ?? = field.tpe
        import fieldType.Underlying as A
        val index = Expr(field.index)
        Expr.quote(Expr.splice(values).at[A](Expr.splice(index))).as_??
      })

    protected def sumCodec[T: Type](leaves: List[(String, ??)]): Codecs => Expr[Arbitrary[T]] = {
      val cases          = Expr(leaves.size)
      val recursiveCases = Expr(recursive)
      codecs => Expr.quote(ArbitraryDerivationRuntime.sum[T](Expr.splice(cases), Expr.splice(recursiveCases), Expr.splice(codecs.local)))
    }
  }
}

// shown where kebsAutoArbitrary is called directly: an implicit search only passes over it
private[scalacheck] object EntryPointErrors {
  def notDerived(tpe: String): String =
    s"Kebs derives an org.scalacheck.Arbitrary only for case classes and sealed hierarchies outside the standard library, not for $tpe: define or import an implicit org.scalacheck.Arbitrary[$tpe]"

  def existing(tpe: String): String =
    s"An org.scalacheck.Arbitrary[$tpe] is in scope already, and wins over a derived one: use it, for example with implicitly[org.scalacheck.Arbitrary[$tpe]]"
}

// the recursive parts of a local instance, as the argument of its level's macro
private[scalacheck] object RecursiveParts {
  def write(parts: List[Int]): String = parts.mkString(",")
  def read(parts: String): List[Int]  = if (parts.isEmpty) Nil else parts.split(',').toList.map(_.toInt)
}

private[scalacheck] object StandardLibrary {
  // ScalaCheck has no instances of these
  val derived: Set[String] = Set("scala.Some", "scala.util.Left", "scala.util.Right")

  def isLeftToScalaCheck(fullName: String): Boolean =
    (fullName.startsWith("scala.") || fullName.startsWith("java.")) && !derived(fullName)
}
