package pl.iterators.kebs.enumeratumtests

import enumeratum.values._
import enumeratum.{Enum, EnumEntry}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum, PickEnum}

// Outside pl.iterators.kebs.enumeratum: its package object has the support traits, which code and types of that package see.
object EnumeratumWithoutSupportTestDomain {
  sealed abstract class Drink(override val entryName: String) extends EnumEntry
  object Drink                                                extends Enum[Drink] {
    case object Tea    extends Drink("tea")
    case object Coffee extends Drink("coffee")
    val values = findValues
  }

  sealed trait Partial extends EnumEntry
  object Partial       extends Enum[Partial] {
    case object A      extends Partial
    case object Hidden extends Partial
    val values = IndexedSeq(A)
  }

  sealed abstract class Cup(val value: Int) extends IntEnumEntry with ValueEnumLikeEntry[Int]
  object Cup                                extends IntEnum[Cup] {
    case object Small extends Cup(1)
    case object Large extends Cup(2)
    val values = findValues
  }

  sealed abstract class Roast(val value: String) extends StringEnumEntry with ValueEnumLikeEntry[String]
  object Roast                                   extends StringEnum[Roast] {
    case object Light extends Roast("light")
    case object Dark  extends Roast("dark")
    val values = findValues
  }

  sealed abstract class Shots(val value: Short) extends ShortEnumEntry with ValueEnumLikeEntry[Short]
  object Shots                                  extends ShortEnum[Shots] {
    case object Single extends Shots(1)
    case object Double extends Shots(2)
    val values = findValues
  }

  object Weekday extends Enumeration {
    val Monday, Tuesday = Value
  }

  sealed trait Reply extends EnumEntry
  object Reply       extends Enum[Reply] {
    case object Yes                      extends Reply
    final case class Other(text: String) extends Reply
    val values: IndexedSeq[Reply] = IndexedSeq(Yes)
  }

  // what a protocol object of kebs 2 has
  object Protocol extends KebsEnumeratum with KebsValueEnumeratum

  final class PickValueEnum[A](val chosen: String)
  trait LowPriorityPickValueEnum {
    implicit def fallback[A]: PickValueEnum[A] = new PickValueEnum[A]("fallback")
  }
  object PickValueEnum extends LowPriorityPickValueEnum {
    implicit def valueEnumBased[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E]): PickValueEnum[E] =
      new PickValueEnum[E]("value enum")
  }
}

class EnumeratumWithoutSupportTests extends AnyFunSuite with Matchers {
  import EnumeratumWithoutSupportTestDomain._

  test("an Enumeratum enum: its values, named by entryName") {
    implicitly[EnumLike[Drink]].values shouldBe List(Drink.Tea, Drink.Coffee)
    implicitly[EnumLike[Drink]].names shouldBe List("tea", "coffee")
    implicitly[EnumLike[Partial]].values shouldBe List(Partial.A)
  }

  test("an Enumeratum value enum: its values") {
    implicitly[ValueEnumLike[Int, Cup]].values shouldBe List(Cup.Small, Cup.Large)
    implicitly[ValueEnumLike[String, Roast]].valueOf("dark") shouldBe Roast.Dark
    implicitly[ValueEnumLike[Short, Shots]].valueOf(2.toShort) shouldBe Shots.Double
  }

  test("an enum of another kind is found too") {
    implicitly[EnumLike[Weekday.Value]].names shouldBe List("Monday", "Tuesday")
  }
}

// as in kebs 2: the support traits in scope say which enums there are
class EnumeratumWithKebsEnumeratumTests extends AnyFunSuite with Matchers with KebsEnumeratum {
  import EnumeratumWithoutSupportTestDomain._

  test("with KebsEnumeratum alone, its enums are found, and no value enum and no enum of another kind") {
    implicitly[PickEnum[Drink]].chosen shouldBe "enum"
    implicitly[EnumLike[Drink]].names shouldBe List("tea", "coffee")
    implicitly[PickValueEnum[Cup]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Roast]].chosen shouldBe "fallback"
    implicitly[PickEnum[Weekday.Value]].chosen shouldBe "fallback"
  }
}

class EnumeratumWithBothTraitsTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  import EnumeratumWithoutSupportTestDomain._

  test("with KebsEnumeratum and KebsValueEnumeratum, their enums are found, and no enum of another kind") {
    implicitly[PickEnum[Drink]].chosen shouldBe "enum"
    implicitly[PickValueEnum[Cup]].chosen shouldBe "value enum"
    implicitly[PickEnum[Weekday.Value]].chosen shouldBe "fallback"
  }
}

class EnumeratumWithACaseClassTests extends AnyFunSuite with Matchers {
  import EnumeratumWithoutSupportTestDomain._

  test("an Enumeratum enum with a case class among its entries is an enum with the support trait only") {
    implicitly[PickEnum[Reply]].chosen shouldBe "fallback"
    locally {
      import Protocol._
      implicitly[PickEnum[Reply]].chosen shouldBe "enum"
      implicitly[EnumLike[Reply]].names shouldBe List("Yes")
    }
  }
}

class EnumeratumWithTwoImportsTests extends AnyFunSuite with Matchers {
  import EnumeratumWithoutSupportTestDomain._
  import EnumeratumWithoutSupportTestDomain.Protocol._
  import pl.iterators.kebs.enumeratum._

  test("with the support traits in scope through two imports, no enum of another kind is found") {
    implicitly[PickEnum[Weekday.Value]].chosen shouldBe "fallback"
  }
}
