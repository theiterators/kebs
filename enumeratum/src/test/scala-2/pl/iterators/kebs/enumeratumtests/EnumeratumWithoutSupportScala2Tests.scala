package pl.iterators.kebs.enumeratumtests

import enumeratum.{Enum, EnumEntry}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.PickEnum

object UnsealedEnumeratumTestDomain {
  trait Plugin  extends EnumEntry
  object Plugin extends Enum[Plugin] {
    case object Audit extends Plugin
    val values: IndexedSeq[Plugin] = IndexedSeq(Audit)
  }
}

class UnsealedEnumeratumTests extends AnyFunSuite with Matchers {
  import EnumeratumWithoutSupportTestDomain.Protocol
  import UnsealedEnumeratumTestDomain._

  test("an Enumeratum enum that is not sealed is an enum with the support trait only") {
    implicitly[PickEnum[Plugin]].chosen shouldBe "fallback"
    locally {
      import Protocol._
      implicitly[PickEnum[Plugin]].chosen shouldBe "enum"
    }
  }
}

class EnumeratumWithTwoImportsScala2Tests extends AnyFunSuite with Matchers {
  import EnumeratumWithoutSupportTestDomain._
  import EnumeratumWithoutSupportTestDomain.Protocol._
  import pl.iterators.kebs.enumeratum._

  test(
    "with the support traits in scope through two imports, no Enumeratum enum is found, as in kebs 2: the two imports hide each other's implicits"
  ) {
    implicitly[PickEnum[Drink]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Cup]].chosen shouldBe "fallback"
  }
}
