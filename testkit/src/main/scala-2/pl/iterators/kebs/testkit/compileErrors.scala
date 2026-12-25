package pl.iterators.kebs.testkit

import scala.language.experimental.macros
import scala.reflect.macros.{TypecheckException, blackbox}

// assertDoesNotCompile does not tell why
object compileErrors {
  def apply(code: String): List[String] = macro CompileErrorsMacros.of
}

final private[testkit] class CompileErrorsMacros(val c: blackbox.Context) {
  import c.universe._

  def of(code: Tree): Tree = code match {
    case Literal(Constant(text: String)) =>
      val errors =
        try {
          c.typecheck(c.parse(s"{ $text }"))
          Nil
        } catch { case e: TypecheckException => List(e.getMessage) }
      q"_root_.scala.List[_root_.java.lang.String](..$errors)"
    case _ => c.abort(c.enclosingPosition, "Not a literal")
  }
}
