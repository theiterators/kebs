package pl.iterators.kebs.enumeratumtests

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.PickEnum

class EnumeratumWithTwoImportsScala3Tests extends AnyFunSuite with Matchers {
  import EnumeratumWithoutSupportTestDomain._
  import EnumeratumWithoutSupportTestDomain.Protocol._
  import pl.iterators.kebs.enumeratum._

  test("with the support traits in scope through two imports, an Enumeratum enum is found, as in kebs 2") {
    implicitly[PickEnum[Drink]].chosen shouldBe "enum"
    implicitly[PickValueEnum[Cup]].chosen shouldBe "value enum"
  }
}
