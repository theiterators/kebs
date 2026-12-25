// outside kebs' packages, as users' types are: inside, the implicits of the package object are in the implicit scope of a type
package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.compileErrors

object SprayTwoProtocolsTestDomain {
  case class Thing(name: String, size: Int)
}

class SprayTwoProtocolsTests extends AnyFunSuite with Matchers {
  import SprayTwoProtocolsTestDomain._

  test("one protocol in scope derives") {
    compileErrors("""
      import pl.iterators.kebs.sprayjson.capitalized._
      implicitly[_root_.spray.json.JsonFormat[Thing]]
    """) shouldBe empty
  }

  test("two protocols in one scope cancel each other's implicits") {
    compileErrors("""
      import pl.iterators.kebs.sprayjson._
      import pl.iterators.kebs.sprayjson.capitalized._
      implicitly[_root_.spray.json.JsonFormat[Thing]]
    """).mkString should include("could not find implicit value")
  }
}
