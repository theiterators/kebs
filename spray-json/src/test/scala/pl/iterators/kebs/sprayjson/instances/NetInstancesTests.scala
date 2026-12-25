package pl.iterators.kebs.sprayjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.samples
import spray.json._

import java.net.URI

class NetInstancesTests extends AnyFunSuite with Matchers with DefaultJsonProtocol with KebsSprayJson with URIString {

  test("a URI is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[URI]]
    val value = samples.uri
    val obj   = new URI(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a URI is rejected") {
    val jf    = implicitly[JsonFormat[URI]]
    val value = samples.notAUri

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a type with an InstanceConverter has no ValueClassLike") {
    import pl.iterators.kebs.core.valueclasses.ValueClassLike

    "implicitly[ValueClassLike[URI, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, URI]]" shouldNot typeCheck
  }
}
