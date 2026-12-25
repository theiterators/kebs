// outside kebs' packages, as users' types are: inside, the implicits of the package object are in the implicit scope of a type
package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.compileErrors

object JsoniterTwoProtocolsTestDomain {
  case class Thing(name: String, size: Int)
}

class JsoniterTwoProtocolsTests extends AnyFunSuite with Matchers {
  import JsoniterTwoProtocolsTestDomain._

  test("one protocol in scope derives") {
    compileErrors("""
      import pl.iterators.kebs.jsoniter.capitalized._
      implicitly[com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[Thing]]
    """) shouldBe empty
  }

  test("two protocols in one scope cancel each other's implicits") {
    compileErrors("""
      import pl.iterators.kebs.jsoniter._
      import pl.iterators.kebs.jsoniter.capitalized._
      implicitly[com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[Thing]]
    """).mkString should include("could not find implicit value")
  }
}
