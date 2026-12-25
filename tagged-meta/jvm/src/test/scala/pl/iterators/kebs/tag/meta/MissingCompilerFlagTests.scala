package pl.iterators.kebs.tag.meta

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.compileTimeOnly
import scala.reflect.runtime.universe._

class MissingCompilerFlagTests extends AnyFunSuite with Matchers {
  test("the compiler can tell which flag @tagged needs") {
    val messages = runtimeMirror(getClass.getClassLoader)
      .staticClass("pl.iterators.kebs.tag.meta.tagged")
      .annotations
      .map(_.tree)
      .filter(_.tpe =:= typeOf[compileTimeOnly])
      .flatMap(_.children.tail)
      .collect { case Literal(Constant(message: String)) => message }
    messages.mkString should include("-Ymacro-annotations")
  }
}
