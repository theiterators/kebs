package pl.iterators.kebs.tagged.circe

import scala.language.experimental.macros
import scala.reflect.macros.whitebox

/** Evidence that there is no implicit A but the one that asks for this. */
final class NoOther[A]

object NoOther {
  implicit def noOther[A]: NoOther[A] = macro NoOtherMacro.noOther[A]
}

final private[tagged] class NoOtherMacro(val c: whitebox.Context) {
  import c.universe._

  def noOther[A: c.WeakTypeTag]: Tree = {
    val A = weakTypeOf[A]
    // the search below tries the one that asks too
    val isAskedAgain = c.openImplicits.count(_.pt =:= weakTypeOf[NoOther[A]]) > 1
    if (isAskedAgain || c.inferImplicitValue(A, silent = true).nonEmpty) c.abort(c.enclosingPosition, s"There is another $A")
    q"new _root_.pl.iterators.kebs.tagged.circe.NoOther[$A]"
  }
}
