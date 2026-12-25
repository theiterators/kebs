package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.reflect.runtime.currentMirror
import scala.tools.reflect.{ToolBox, ToolBoxError}

object ValueClassScala2ErrorDomain {
  final case class Two(a: Int, b: Int)
  final case class Closed private (value: String)
  object Closed { private def apply(value: String): Closed = new Closed(value) }
}

// assertDoesNotCompile does not tell why
class ValueClassScala2ErrorTests extends AnyFunSuite with Matchers {
  private def error(code: String): String = {
    val toolBox = currentMirror.mkToolBox()
    intercept[ToolBoxError](
      toolBox.typecheck(
        toolBox.parse(s"import pl.iterators.kebs.core.macros._; import pl.iterators.kebs.core.ValueClassScala2ErrorDomain._; $code")
      )
    ).getMessage
  }

  test("errors name the type, without colour codes") {
    val two    = error("ValueClass.derived[Two]")
    val closed = error("ValueClassLike.repFromCaseClass[Closed, String](ValueClass.unchecked[Closed])")
    two should include("Two must have exactly one field")
    closed should include("Closed cannot be built here")
    two + closed should not include "\u001b"
  }
}
