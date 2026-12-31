// outside kebs' packages, as users' types are: inside, the implicits of the package object are in the implicit scope of a type
package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.naming.Naming
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.compileErrors

object PlayTwoProtocolsTestDomain {
  case class Thing(name: String, size: Int)

  object Capitalized extends KebsPlayJson {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.capitalized)
  }
}

class PlayTwoProtocolsTests extends AnyFunSuite with Matchers {
  import PlayTwoProtocolsTestDomain._

  test("one protocol in scope derives") {
    compileErrors("""
      import Capitalized._
      implicitly[_root_.play.api.libs.json.OWrites[Thing]]
    """) shouldBe empty
  }

  test("two protocols in one scope cancel each other's implicits") {
    compileErrors("""
      import pl.iterators.kebs.playjson._
      import Capitalized._
      implicitly[_root_.play.api.libs.json.OWrites[Thing]]
    """).mkString should include("No Json serializer as JsObject found")
  }
}
