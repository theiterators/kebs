package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, KebsEnumNaming}
import pl.iterators.kebs.core.naming.Naming

object EnumNamingTestDomain {
  sealed trait Tone
  case object Light   extends Tone
  case object DarkRed extends Tone
  val tones: EnumLike[Tone] = EnumLike[Tone](List(Light, DarkRed), _.toString)

  sealed trait DataUnit
  case object Megabit  extends DataUnit
  case object Megabyte extends DataUnit
  val units: EnumLike[DataUnit] = EnumLike[DataUnit](List(Megabit, Megabyte), { case Megabit => "Mb"; case Megabyte => "MB" })
}

class EnumNamingTests extends AnyFunSuite with Matchers {
  import EnumNamingTestDomain._

  test("identity keeps the EnumLike as it is") {
    EnumNaming.default.applyTo(tones) should be theSameInstanceAs tones
  }

  test("a naming style renames the entries") {
    EnumNaming.screamingSnakeCase.applyTo(tones).names shouldBe List("LIGHT", "DARK_RED")
    EnumNaming.uppercase.applyTo(tones).getName(DarkRed) shouldBe "DARKRED"
  }

  test("an entry's name is transformed once per enum") {
    var calls = 0
    val named = EnumNaming(Naming.custom { name => calls += 1; name.reverse }).applyTo(tones)
    named.getName(Light) shouldBe "thgiL"
    named.getName(Light) shouldBe "thgiL"
    named.names shouldBe List("thgiL", "deRkraD")
    named.withNameOption("thgiL") shouldBe Some(Light)
    calls shouldBe 2
  }

  test("an entry that `values` leaves out is renamed too") {
    EnumNaming.snakeCase.applyTo(EnumLike[Tone](List(Light), _.toString)).getName(DarkRed) shouldBe "dark_red"
  }

  test("toString shows the naming") {
    EnumNaming.snakeCase.toString shouldBe "EnumNaming(Naming.snakeCase, caseInsensitive = true)"
  }

  test("lookup is case-insensitive by default, strict on request") {
    val named = EnumNaming.screamingSnakeCase.applyTo(tones)
    EnumNaming.screamingSnakeCase.lookup(named, "dark_red") shouldBe Some(DarkRed)
    EnumNaming(Naming.screamingSnakeCase, caseInsensitive = false).lookup(named, "dark_red") shouldBe None
    EnumNaming(Naming.screamingSnakeCase, caseInsensitive = false).lookup(named, "DARK_RED") shouldBe Some(DarkRed)
  }

  test("an exact match wins over a case-insensitive one") {
    EnumNaming.default.lookup(units, "MB") shouldBe Some(Megabyte)
    EnumNaming.default.lookup(units, "Mb") shouldBe Some(Megabit)
    EnumNaming.default.lookup(units, "mB") shouldBe Some(Megabit)
  }

  test("where a naming gives two entries one name, the first is found in any case") {
    val named = EnumNaming.uppercase.applyTo(units)
    List("MB", "mb", "Mb").map(EnumNaming.uppercase.lookup(named, _)) shouldBe List.fill(3)(Some(Megabit))
  }

  test("an object's kebsEnumNaming is the default until it is overridden") {
    object Plain   extends KebsEnumNaming
    object Renamed extends KebsEnumNaming { override def kebsEnumNaming: EnumNaming = EnumNaming.kebabCase }
    Plain.kebsEnumNaming should be theSameInstanceAs EnumNaming.default
    Renamed.kebsEnumNaming should be theSameInstanceAs EnumNaming.kebabCase
  }

  test("there is no implicit EnumNaming: the object's kebsEnumNaming is the one way in") {
    assertDoesNotCompile("implicitly[EnumNaming]")
  }
}
