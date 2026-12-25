package pl.iterators.kebs.enums

import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enums.internal.EnumMacrosImpl

import scala.annotation.tailrec
import scala.language.experimental.macros
import scala.reflect.macros.blackbox

trait KebsEnum {
  implicit def enumScala[E <: Enumeration#Value]: EnumLike[E] = macro EnumMacros.enumerationLikeImpl[E]
}

trait KebsValueEnum {
  // the evidence is what lets Scala 2 infer V in codecs shaped like valueEnumCodec[V, E <: ValueEnumLikeEntry[V]]
  // format: off
  implicit def kebsValueEnumScala[V, E <: ValueEnumLikeEntry[V]](implicit ev: E <:< ValueEnumLikeEntry[V]): ValueEnumLike[V, E] = macro EnumMacros.valueEnumLikeImpl[V, E]
  // format: on
}

// an abort only skips the implicit candidate
final private[enums] class EnumMacros(val c: blackbox.Context) extends hearth.MacroCommonsScala2 with EnumMacrosImpl {
  import c.universe._

  def enumerationLikeImpl[E: c.WeakTypeTag]: c.Expr[EnumLike[E]] = deriveEnumLike[E](enumerationValues[E])

  def valueEnumLikeImpl[V: c.WeakTypeTag, E <: ValueEnumLikeEntry[V]: c.WeakTypeTag](
      ev: c.Expr[E <:< ValueEnumLikeEntry[V]]
  ): c.Expr[ValueEnumLike[V, E]] = deriveValueEnumLike[V, E](enumCases[E])

  // Obj.values, as in kebs 2: id order, inherited values, alias vals listed once
  private def enumerationValues[E: c.WeakTypeTag]: c.Expr[List[E]] = {
    @tailrec def dealiased(tpe: c.universe.Type): c.universe.Type = { val d = tpe.dealias; if (d eq tpe) tpe else dealiased(d) }
    dealiased(weakTypeOf[E]) match {
      case TypeRef(prefix, _, _) if prefix.typeSymbol.isModuleClass =>
        val enumeration = c.universe.internal.gen.mkAttributedQualifier(prefix)
        c.Expr[List[E]](q"$enumeration.values.toList.asInstanceOf[_root_.scala.List[${weakTypeOf[E]}]]")
      case _ => c.abort(c.enclosingPosition, s"${weakTypeOf[E]} is not a value of a scala.Enumeration object")
    }
  }
}
