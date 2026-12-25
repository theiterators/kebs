package pl.iterators.kebs.tagged.circe

import scala.quoted.*

/** Evidence that there is no implicit A but the one that asks for this. NotGiven does not see that inside another search. */
final class NoOther[A]

object NoOther {
  transparent inline implicit def noOther[A]: NoOther[A] = ${ NoOtherMacro.noOther[A] }
}

private[tagged] object NoOtherMacro {
  def noOther[A: Type](using Quotes): Expr[NoOther[A]] = {
    import quotes.reflect.*
    val asking = List("taggedEncoder", "taggedDecoder").flatMap(TypeRepr.of[KebsTaggedCirce].typeSymbol.methodMember)
    if (Expr.summonIgnoring[A](asking*).nonEmpty) report.errorAndAbort(s"There is another ${Type.show[A]}")
    '{ new NoOther[A] }
  }
}
