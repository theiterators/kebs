package pl.iterators.kebs.enumeratum

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

object EnumeratumNames extends KebsEnumeratum with KebsValueEnumeratum

// users hide and call them by name, so the names are the same on both Scala versions
class ImplicitNamesTests extends AnyFunSuite with Matchers {
  import EnumeratumEntryNameTest.Status
  import ValueEnumeratumOrderTestDomain.Distance

  test("enumLikeFromEnumeratum gives the EnumLike of an enumeratum enum") {
    EnumeratumNames.enumLikeFromEnumeratum[Status].withName("is-active") shouldBe Status.Active
  }

  test("valueEnumLikeFromEnumeratum gives the ValueEnumLike of an enumeratum value enum") {
    EnumeratumNames.valueEnumLikeFromEnumeratum[Long, Distance].withValue(1609L) shouldBe Distance.Mile
  }
}
