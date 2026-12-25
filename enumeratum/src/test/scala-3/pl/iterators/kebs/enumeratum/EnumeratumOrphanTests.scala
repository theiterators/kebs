package pl.iterators.kebs.enumeratum

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.EnumLike

// no Enum companion: kebs 2 listed the case objects via the Mirror
class EnumeratumOrphanTests extends AnyFunSuite with Matchers with KebsEnumeratum {
  import EnumeratumOrphanTestDomain._

  test("EnumEntry without an Enum companion still gets an EnumLike of its case objects") {
    implicitly[PickEnum[Orphan]].chosen shouldBe "enum"
    implicitly[EnumLike[Orphan]].values shouldBe List(O1, O2)
  }
}
