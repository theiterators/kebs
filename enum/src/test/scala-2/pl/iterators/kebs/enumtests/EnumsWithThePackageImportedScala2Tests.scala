package pl.iterators.kebs.enumtests

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class EnumsWithThePackageImportedScala2Tests extends AnyFunSuite with Matchers {
  import EnumsWithoutSupportTestDomain._
  import pl.iterators.kebs.enums._

  test("with pl.iterators.kebs.enums._ imported, no value enum is, as in kebs 2: its package object had KebsEnum only") {
    implicitly[PickValueEnumLike[Moon]].chosen shouldBe "fallback"
  }
}
