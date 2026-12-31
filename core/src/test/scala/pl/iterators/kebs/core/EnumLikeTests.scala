package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

object EnumLikeTestDomain {
  sealed trait Tone
  case object Light   extends Tone
  case object Dark    extends Tone
  case object DarkRed extends Tone
  case object A1      extends Tone
  case object A2      extends Tone
  case object Clash   extends Tone

  val names: Map[Tone, String] = Map(Light -> "Light", Dark -> "Dark", DarkRed -> "DarkRed", A1 -> "a1", A2 -> "A2", Clash -> "DARK")
  val tones: List[Tone]        = List(Light, Dark, DarkRed, A1, A2, Clash)
}

object HandWrittenEnumLikeTestDomain {
  sealed abstract class Weekday(val label: String)
  case object Monday    extends Weekday("mon")
  case object Tuesday   extends Weekday("tue")
  case object Wednesday extends Weekday("wed")
  case object Thursday  extends Weekday("thu")
  case object Friday    extends Weekday("fri")
  case object Saturday  extends Weekday("sat")

  val weekdays: List[Weekday] = List(Monday, Tuesday, Wednesday, Thursday, Friday, Saturday)

  val handWritten: EnumLike[Weekday] = new EnumLike[Weekday] {
    def values: List[Weekday]       = weekdays
    def getName(e: Weekday): String = e.label
  }

  final case class Grade(value: Int) extends ValueEnumLikeEntry[Int]
  val grades: ValueEnumLike[Int, Grade] = ValueEnumLike(List(Grade(3), Grade(1), Grade(2)))
}

class EnumLikeTests extends AnyFunSuite with Matchers {
  import EnumLikeTestDomain._

  private val enumLike = EnumLike[Tone](tones, names)

  test("case-insensitive lookup") {
    enumLike.withNameInsensitiveOption("darkred") shouldBe Some(DarkRed)
    enumLike.withNameInsensitiveOption("nope") shouldBe None
  }

  test("case-insensitive collision: first in declaration order wins") {
    enumLike.withNameInsensitiveOption("dark") shouldBe Some(Dark)
  }

  test("case-insensitive lookup does not depend on the locale (equalsIgnoreCase semantics)") {
    EnumLike[String](List("İx"), identity).withNameInsensitiveOption("ix") shouldBe Some("İx")
  }

  test("uppercase-only lookup") {
    enumLike.withNameUppercaseOnlyOption("DARKRED") shouldBe Some(DarkRed)
    enumLike.withNameUppercaseOnlyOption("DarkRed") shouldBe None
    enumLike.withNameUppercaseOnlyOption("DARK") shouldBe Some(Dark)
  }

  test("lowercase-only lookup") {
    enumLike.withNameLowercaseOnlyOption("a2") shouldBe Some(A2)
    enumLike.withNameLowercaseOnlyOption("A2") shouldBe None
  }

  test("derived lookups delegate to the maps") {
    enumLike.withNameIgnoreCase("LIGHT") shouldBe Light
    enumLike.valueOfIgnoreCase("dArK") shouldBe Dark
    an[NoSuchElementException] should be thrownBy enumLike.withNameUppercaseOnly("Light")
  }

  test("a hand-written instance keeps the order of its values") {
    import HandWrittenEnumLikeTestDomain._
    handWritten.values shouldBe weekdays
    handWritten.names shouldBe List("mon", "tue", "wed", "thu", "fri", "sat")
    weekdays.indices.map(handWritten.fromOrdinal) shouldBe weekdays
    weekdays.map(handWritten.indexOf) shouldBe weekdays.indices
  }

  test("a hand-written instance has all lookups, computed once") {
    import HandWrittenEnumLikeTestDomain._
    handWritten.valuesToNamesMap shouldBe weekdays.map(d => d -> d.label).toMap
    handWritten.withName("wed") shouldBe Wednesday
    handWritten.valueOf("fri") shouldBe Friday
    handWritten.withNameUppercaseOnly("SAT") shouldBe Saturday
    handWritten.withNameIgnoreCase("Tue") shouldBe Tuesday
    handWritten.withNameOption("sun") shouldBe None
    handWritten.valuesToNamesMap should be theSameInstanceAs handWritten.valuesToNamesMap
    handWritten.getNamesToValuesMap should be theSameInstanceAs handWritten.getNamesToValuesMap
  }

  test("the message for an unknown name lists the names in declaration order") {
    import HandWrittenEnumLikeTestDomain._
    handWritten.unknownNameMessage("sun") shouldBe "sun should be one of mon, tue, wed, thu, fri, sat"
    the[NoSuchElementException] thrownBy handWritten.withName(
      "sun"
    ) should have message "sun should be one of mon, tue, wed, thu, fri, sat"
    the[NoSuchElementException] thrownBy EnumNaming.uppercase.lookupOrThrow(EnumNaming.uppercase.applyTo(handWritten), "sun") should
    have message "sun should be one of MON, TUE, WED, THU, FRI, SAT"
  }

  test("of two entries with the same name, the first is found, whatever the lookup, and the message lists the name once") {
    val twins = EnumLike[String](List("a1", "a2", "b"), _.take(1))
    twins.withNameOption("a") shouldBe Some("a1")
    twins.withNameInsensitiveOption("A") shouldBe Some("a1")
    twins.getNamesToValuesMap shouldBe Map("a" -> "a1", "b" -> "b")
    twins.unknownNameMessage("c") shouldBe "c should be one of a, b"
    twins.names shouldBe List("a", "a", "b")
  }

  test("the message for an unknown value lists the values in declaration order") {
    import HandWrittenEnumLikeTestDomain._
    grades.unknownValueMessage(4) shouldBe "4 is not a member of 3, 1, 2"
    the[NoSuchElementException] thrownBy grades.withValue(4) should have message "4 is not a member of 3, 1, 2"
  }
}
