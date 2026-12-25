package pl.iterators.kebs.core.valueclasses

import pl.iterators.kebs.core.macros.internal.ValueClassLikeMacrosImpl

import scala.quoted.*

private[core] object ValueClassLikeHints {
  final val mark       = "derives ValueClass, CaseClass1ToValueClass in scope, or an implicit ValueClass.derived in its companion"
  final val opaqueType = "An opaque type has one if its companion extends Opaque of kebs-opaque. "
}

private[core] trait ValueClassLikeCompat {
  // Not guarded by a Mirror: Mirror.fromProduct is not used to build it, and the Scala team rules that a Mirror should only be
  // synthesised for public constructors (scala/scala3#27649). Transparent, so that a type kebs cannot build skips this
  // candidate (silently, as on Scala 2), and the expansion's type fixes F1.
  transparent inline implicit def repFromCaseClass[T <: Product, F1](using marked: ValueClass[T]): ValueClassLike[T, F1] =
    ${ ValueClassLikeMacros.materialize[T, F1] }
}

private[core] trait ValueClassCompat {
  inline def derived[VC]: ValueClass[VC] = ${ ValueClassLikeMacros.marker[VC] }
}

final private[core] class ValueClassLikeMacros(q: Quotes) extends hearth.MacroCommonsScala3(using q), ValueClassLikeMacrosImpl {
  override protected def readsPrivateField: Boolean = true
}

private[core] object ValueClassLikeMacros {
  // tried in every search for a ValueClassLike of a Product, tuples included, so it gives up before hearth's set-up
  def materialize[T <: Product: Type, F1: Type](using q: Quotes): Expr[ValueClassLike[T, F1]] = {
    import q.reflect.*
    val symbol = TypeRepr.of[T].dealias.typeSymbol
    if (!symbol.isClassDef || !symbol.flags.is(Flags.Case) || symbol.flags.is(Flags.Module))
      report.errorAndAbort(s"${symbol.name} is not a case class") // Type.show would cost more than the rest
    if (symbol.primaryConstructor.paramSymss.filterNot(_.headOption.exists(_.isType)).flatten.size != 1)
      report.errorAndAbort(s"To derive ValueClassLike, ${symbol.name} must have exactly one field")
    plain[T].getOrElse(new ValueClassLikeMacros(q).deriveValueClassLike[T].value).asInstanceOf[Expr[ValueClassLike[T, F1]]]
  }

  // The usual case without hearth, whose set-up costs more than the rest of an expansion, made at each search: a public case
  // class with a public field and no apply of its own, built with its constructor as its synthetic apply would be.
  private def plain[T: Type](using q: Quotes): Option[Expr[ValueClassLike[T, ?]]] = {
    import q.reflect.*
    def isPublic(symbol: Symbol): Boolean =
      !symbol.flags.is(Flags.Private) && !symbol.flags.is(Flags.Protected) && symbol.privateWithin.isEmpty &&
        symbol.protectedWithin.isEmpty
    val tpe         = TypeRepr.of[T].dealias
    val cls         = tpe.typeSymbol
    val constructor = cls.primaryConstructor
    val parameters  = constructor.paramSymss.filterNot(_.headOption.exists(_.isType)).flatten
    val ownApply    = cls.companionModule.methodMember("apply").exists(!_.flags.is(Flags.Synthetic))
    (parameters, cls.caseFields) match {
      case (List(_), List(field))
          if cls.flags.is(Flags.Case) && !cls.flags.is(Flags.Abstract) && field.isValDef && isPublic(constructor) && isPublic(
            field
          ) && !ownApply =>
        tpe.memberType(field).asType match {
          case '[f] =>
            def construct(value: Expr[f]): Expr[T] =
              New(Inferred(tpe)).select(constructor).appliedToTypes(tpe.typeArgs).appliedTo(value.asTerm).asExprOf[T]
            def access(obj: Expr[T]): Expr[f] = obj.asTerm.select(field).asExprOf[f]
            Some('{ new ValueClassLike[T, f]((value: f) => ${ construct('value) }, (obj: T) => ${ access('obj) }) })
        }
      case _ => None
    }
  }

  def marker[VC: Type](using q: Quotes): Expr[ValueClass[VC]] = {
    new ValueClassLikeMacros(q).checkValueClass[VC]
    '{ ValueClass.unchecked[VC] }
  }
}
