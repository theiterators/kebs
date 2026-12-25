package pl.iterators.kebs.instances.net

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.instances.InstanceConverter.DecodeErrorException

import java.net.URI

class NetInstancesTests extends AnyFunSuite with Matchers with URIString {

  test("a URI is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[URI, String]]
    val value = "www.test.pl"
    val obj   = new URI(value)

    ico.decode(value) shouldEqual obj
    ico.encode(obj) shouldEqual value
  }

  test("what is not a URI is rejected") {
    val ico   = implicitly[InstanceConverter[URI, String]]
    val value = "not a URI"

    assertThrows[DecodeErrorException](ico.decode(value))
  }
}
