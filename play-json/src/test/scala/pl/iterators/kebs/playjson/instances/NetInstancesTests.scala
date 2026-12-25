package pl.iterators.kebs.playjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.testkit.samples
import play.api.libs.json.{Format, JsError, JsString, JsSuccess}

import java.net.URI

class NetInstancesTests extends AnyFunSuite with Matchers with URIString {
  import pl.iterators.kebs.playjson._

  test("a URI is written in its standard format and read back") {
    val jf    = implicitly[Format[URI]]
    val value = samples.uri
    val obj   = new URI(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a URI is rejected") {
    val jf    = implicitly[Format[URI]]
    val value = samples.notAUri

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a type with an InstanceConverter has no ValueClassLike") {

    "implicitly[ValueClassLike[URI, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, URI]]" shouldNot typeCheck
  }
}
