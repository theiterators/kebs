package pl.iterators.kebs.circe.instances

import io.circe.{Decoder, Encoder, Json}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.testkit.samples

import java.net.URI

class NetInstancesTests extends AnyFunSuite with Matchers with KebsCirce with URIString {

  test("a URI is written in its standard format and read back") {
    val decoder = implicitly[Decoder[URI]]
    val encoder = implicitly[Encoder[URI]]
    val value   = samples.uri
    val obj     = new URI(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a URI is rejected") {
    val decoder = implicitly[Decoder[URI]]
    val value   = samples.notAUri

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a type with an InstanceConverter has no ValueClassLike") {

    "implicitly[ValueClassLike[URI, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, URI]]" shouldNot typeCheck
  }
}
