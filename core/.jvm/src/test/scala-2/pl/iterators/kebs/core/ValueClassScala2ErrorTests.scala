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
        toolBox.parse(s"import pl.iterators.kebs.core.valueclasses._; import pl.iterators.kebs.core.ValueClassScala2ErrorDomain._; $code")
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

  test("a missing ValueClassLike is explained in Scala 2's terms") {
    val message = error("implicitly[ValueClassLike[Two, Int]]")
    message should include("(CaseClass1ToValueClass in scope, or an implicit ValueClass.derived in its companion)")
    message should include("accessible here. Otherwise, define one in the type's companion")
    message should (not include "derives ValueClass" and not include "opaque")
  }

  test("a derivation inside another search does not name one module's methods only") {
    val toolBox = currentMirror.mkToolBox()
    val message = intercept[ToolBoxError](
      toolBox.compile(toolBox.parse("pl.iterators.kebs.core.macros.internal.JsonPlaceholder.unavailable[Int]"))
    ).getMessage
    message should include("Define the instance outside it, as an implicit val with its type written out")
    message should not include "JsonValueCodec"
  }
}
