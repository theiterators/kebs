package pl.iterators.kebs.core.enums

import pl.iterators.kebs.core.macros.internal.EnumSupportMacrosImpl

import scala.deriving.Mirror
import scala.quoted.*

// Transparent, all of them: a type whose entries cannot be listed skips the candidate, and is then no enum for kebs.
// So does every type where a support trait of kebs 2 is in scope: the enums are then those of the traits, as in kebs 2.
private[enums] trait LowPriorityEnumLikeDerivation {
  transparent inline implicit def ofScalaEnum[E <: scala.reflect.Enum](using m: Mirror.SumOf[E]): EnumLike[E] = ${
    EnumSupportMacros.ofScalaEnum[E]
  }
  transparent inline implicit def ofEnumeration[E <: Enumeration#Value]: EnumLike[E] = ${ EnumSupportMacros.ofEnumeration[E] }
}

private[enums] trait EnumLikeDerivation extends LowPriorityEnumLikeDerivation {
  // Enumeratum, which kebs-core does not depend on: a sealed type whose entries have an entryName
  transparent inline implicit def ofEntryName[E <: { def entryName: String }](using m: Mirror.SumOf[E]): EnumLike[E] = ${
    EnumSupportMacros.ofEntryName[E]
  }
}

private[enums] trait ValueEnumLikeDerivation {
  transparent inline implicit def ofValueEnum[V, E <: ValueEnumLikeEntry[V]](using m: Mirror.SumOf[E]): ValueEnumLike[V, E] = ${
    EnumSupportMacros.ofValueEnum[V, E]
  }
}

final private[kebs] class EnumSupportMacros(q: Quotes) extends hearth.MacroCommonsScala3(using q), EnumSupportMacrosImpl

private[kebs] object EnumSupportMacros {
  def ofScalaEnum[E: Type](using q: Quotes): Expr[EnumLike[E]] = {
    withoutSupportTraits[E]
    val macros = new EnumSupportMacros(q)
    macros.enumLikeOf[E](macros.casesOf[E], macros.byToString[E])
  }

  def ofEntryName[E: Type](using q: Quotes): Expr[EnumLike[E]] = {
    withoutSupportTraits[E]
    val macros  = new EnumSupportMacros(q)
    val entries = macros.entriesFound[E](extendsClass[E]("enumeratum.EnumEntry"))(macros.caseObjectsOf[E])
    macros.enumLikeOf[E](entries, '{ (e: E) => ${ entryNameOf[E]('e) } })
  }

  def ofEnumeration[E: Type](using q: Quotes): Expr[EnumLike[E]] = {
    withoutSupportTraits[E]
    enumeration[E]
  }

  def ofValueEnum[V: Type, E <: ValueEnumLikeEntry[V]: Type](using q: Quotes): Expr[ValueEnumLike[V, E]] = {
    withoutSupportTraits[E]
    val macros  = new EnumSupportMacros(q)
    val entries = macros.entriesFound[E](extendsClass[E]("enumeratum.values.ValueEnumEntry"))(macros.caseObjectsOf[E])
    macros.valueEnumLikeOf[V, E](entries)
  }

  // Enumeratum, which kebs-core does not depend on, is told by the name of a class
  private def extendsClass[E: Type](fullName: String)(using q: Quotes): Boolean = {
    import q.reflect.*
    TypeRepr.of[E].baseClasses.exists(_.fullName == fullName)
  }

  // Asked for the enum, so that an object the enum is declared in counts. Found twice (two imported objects with the same
  // support trait) is in scope, too.
  private def withoutSupportTraits[E: Type](using q: Quotes): Unit = {
    import q.reflect.*
    val inScope = List(
      TypeRepr.of[EnumSupportTrait.KebsEnum[E]],
      TypeRepr.of[EnumSupportTrait.KebsValueEnum[E]],
      TypeRepr.of[EnumSupportTrait.KebsEnumeratum[E]],
      TypeRepr.of[EnumSupportTrait.KebsValueEnumeratum[E]]
    ).exists { supportTrait =>
      Implicits.search(supportTrait) match {
        case _: ImplicitSearchSuccess => true
        case _: AmbiguousImplicits    => true
        case _                        => false
      }
    }
    if (inScope) report.errorAndAbort(EnumSupportTrait.inScope(Type.show[E]))
  }

  // a call on the type itself: nothing is looked up at run time
  private def entryNameOf[E: Type](entry: Expr[E])(using q: Quotes): Expr[String] = {
    import q.reflect.*
    Select.unique(entry.asTerm, "entryName").asExprOf[String]
  }

  // Obj.values, as in kebs 2: id order, inherited values, alias vals listed once. E may be a class of only some of them.
  def enumeration[E: Type](using q: Quotes): Expr[EnumLike[E]] = {
    import q.reflect.*
    val enumeration = TypeRepr.of[E].dealias match {
      case TypeRef(prefix: TermRef, _) if prefix.termSymbol.flags.is(Flags.Module) =>
        Ref.term(prefix).asExprOf[Enumeration]
      case TypeRef(ThisType(module), _) if module.typeSymbol.flags.is(Flags.Module) =>
        Ref(module.typeSymbol.companionModule).asExprOf[Enumeration]
      case _ => report.errorAndAbort(s"${Type.show[E]} is not a value of a scala.Enumeration object")
    }
    val values = '{ $enumeration.values.toList.filter(_.isInstanceOf[E]).asInstanceOf[List[E]] }
    val macros = new EnumSupportMacros(q)
    macros.enumLikeOf[E](values, macros.byToString[E])
  }
}
