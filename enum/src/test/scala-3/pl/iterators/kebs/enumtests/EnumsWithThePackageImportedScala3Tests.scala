package pl.iterators.kebs.enumtests

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class EnumsWithThePackageImportedScala3Tests extends AnyFunSuite with Matchers {
  import EnumsWithoutSupportTestDomain._
  import pl.iterators.kebs.enums._

  test("with pl.iterators.kebs.enums._ imported, a value enum is found, as in kebs 2: its package object had KebsValueEnum too") {
    implicitly[PickValueEnumLike[Moon]].chosen shouldBe "value enum"
  }
}
