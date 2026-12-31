package pl.iterators.kebs.core.enums

import pl.iterators.kebs.core.macros.internal.EnumSupportMacrosImpl

import scala.annotation.tailrec
import scala.language.experimental.macros
import scala.reflect.macros.blackbox

// An abort only skips the implicit candidate: a type whose entries cannot be listed is then no enum for kebs.
// So is every type where a support trait of kebs 2 is in scope: the enums are then those of the traits, as in kebs 2.
private[enums] trait LowPriorityEnumLikeDerivation {
  implicit def ofEnumeration[E <: Enumeration#Value]: EnumLike[E] = macro EnumSupportMacros.ofEnumerationImpl[E]
}

private[enums] trait EnumLikeDerivation extends LowPriorityEnumLikeDerivation {
  // Enumeratum, which kebs-core does not depend on: a sealed type whose entries have an entryName
  implicit def ofEntryName[E <: { def entryName: String }]: EnumLike[E] = macro EnumSupportMacros.ofEntryNameImpl[E]
}

private[enums] trait ValueEnumLikeDerivation {
  // the evidence is what lets Scala 2 infer V in codecs shaped like valueEnumCodec[V, E <: ValueEnumLikeEntry[V]]
  // format: off
  implicit def ofValueEnum[V, E <: ValueEnumLikeEntry[V]](implicit ev: E <:< ValueEnumLikeEntry[V]): ValueEnumLike[V, E] = macro EnumSupportMacros.ofValueEnumImpl[V, E]
  // format: on
}

final private[kebs] class EnumSupportMacros(val c: blackbox.Context) extends hearth.MacroCommonsScala2 with EnumSupportMacrosImpl {
  import c.universe._

  def enumerationImpl[E: c.WeakTypeTag]: c.Expr[EnumLike[E]] = enumLikeOf[E](enumerationValues[E], byToString[E])

  def ofEnumerationImpl[E: c.WeakTypeTag]: c.Expr[EnumLike[E]] = {
    withoutSupportTraits[E]()
    enumerationImpl[E]
  }

  // as with kebs-enumeratum on Scala 2, the entries are those of the companion: without its values this is no enum.
  // The name is a call on the type itself: nothing is looked up at run time.
  def ofEntryNameImpl[E: c.WeakTypeTag]: c.Expr[EnumLike[E]] = {
    withoutSupportTraits[E]()
    val entries = entriesFound[E](extendsClass[E]("enumeratum.EnumEntry"))(None)
    enumLikeOf[E](entries, c.Expr[E => String](q"(e: ${weakTypeOf[E]}) => e.entryName"))
  }

  def ofValueEnumImpl[V: c.WeakTypeTag, E <: ValueEnumLikeEntry[V]: c.WeakTypeTag](
      ev: c.Expr[E <:< ValueEnumLikeEntry[V]]
  ): c.Expr[ValueEnumLike[V, E]] = {
    withoutSupportTraits[E]()
    valueEnumLikeOf[V, E](entriesFound[E](extendsClass[E]("enumeratum.values.ValueEnumEntry"))(caseObjectsOf[E]))
  }

  // Enumeratum, which kebs-core does not depend on, is told by the name of a class
  private def extendsClass[E: c.WeakTypeTag](fullName: String): Boolean = weakTypeOf[E].baseClasses.exists(_.fullName == fullName)

  private def withoutSupportTraits[E: c.WeakTypeTag](): Unit = {
    val inScope = List(
      typeOf[EnumSupportTrait.KebsEnum[_]]            -> "kebsEnumInScope",
      typeOf[EnumSupportTrait.KebsValueEnum[_]]       -> "kebsValueEnumInScope",
      typeOf[EnumSupportTrait.KebsEnumeratum[_]]      -> "kebsEnumeratumInScope",
      typeOf[EnumSupportTrait.KebsValueEnumeratum[_]] -> "kebsValueEnumeratumInScope"
    ).exists { case (supportTrait, name) =>
      // asked for the enum, so that an object the enum is declared in counts. Found twice is in scope, too.
      val marker = appliedType(supportTrait.typeConstructor, weakTypeOf[E])
      failureOf(q"_root_.scala.Predef.implicitly[$marker]").forall(_.contains("ambiguous implicit values")) ||
      // an implicit search does not see a name that two wildcard imports bring in. The enums of kebs 2 were gone there as well.
      failureOf(Ident(TermName(name))).exists(_.contains("is ambiguous"))
    }
    if (inScope) c.abort(c.enclosingPosition, EnumSupportTrait.inScope(weakTypeOf[E].toString))
  }

  // typecheck and not inferImplicitValue, which reports an ambiguity to the user even when it is silent
  private def failureOf(tree: Tree): Option[String] =
    try { c.typecheck(tree, silent = false); None }
    catch { case failed: scala.reflect.macros.TypecheckException => Some(failed.msg) }

  // Obj.values, as in kebs 2: id order, inherited values, alias vals listed once. E may be a class of only some of them.
  private def enumerationValues[E: c.WeakTypeTag]: c.Expr[List[E]] = {
    @tailrec def dealiased(tpe: c.universe.Type): c.universe.Type = { val d = tpe.dealias; if (d eq tpe) tpe else dealiased(d) }
    dealiased(weakTypeOf[E]) match {
      case TypeRef(prefix, _, _) if prefix.typeSymbol.isModuleClass =>
        val enumeration = c.universe.internal.gen.mkAttributedQualifier(prefix)
        val entry       = weakTypeOf[E]
        c.Expr[List[E]](q"$enumeration.values.toList.filter(_.isInstanceOf[$entry]).asInstanceOf[_root_.scala.List[$entry]]")
      case _ => c.abort(c.enclosingPosition, s"${weakTypeOf[E]} is not a value of a scala.Enumeration object")
    }
  }
}
