package pl.iterators.kebs.enumeratum

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

// no Enum companion: no instance, as in kebs 2
class EnumeratumOrphanTests extends AnyFunSuite with Matchers with KebsEnumeratum {
  import EnumeratumOrphanTestDomain._

  test("EnumEntry without an Enum companion falls back silently") {
    implicitly[PickEnum[Orphan]].chosen shouldBe "fallback"
  }
}
