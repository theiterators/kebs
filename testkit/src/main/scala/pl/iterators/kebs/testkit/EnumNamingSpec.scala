package pl.iterators.kebs.testkit

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.core.naming.Naming

object EnumNamingSpec {
  // not a case class, a sealed type or an enum: an EnumLike is the only thing a module can use
  final class Shade private (val name: String) {
    override def toString: String = name
  }
  object Shade {
    val Red      = new Shade("Red")
    val DarkBlue = new Shade("DarkBlue")
    // two names that differ only in case
    val Megabit  = new Shade("Mb")
    val Megabyte = new Shade("MB")

    val values: List[Shade]                = List(Red, DarkBlue, Megabit, Megabyte)
    implicit val enumLike: EnumLike[Shade] = EnumLike(values, _.name)
  }
}

/** What every module that writes or reads enums by name does with the `kebsEnumNaming` of the object it is mixed into. */
abstract class EnumNamingSpec extends AnyFunSuite with Matchers {
  import EnumNamingSpec._

  /** An object of the module: what it writes for an entry and what it reads from a name, with the module's message on the left. */
  protected trait Wire {
    def write(shade: Shade): String               = fail("this module does not write enums")
    def read(name: String): Either[String, Shade] = fail("this module does not read enums")
  }

  protected def default: Wire
  protected def configured(naming: EnumNaming): Wire

  /** An object whose member for this usage is `naming`, and whose kebsEnumNaming is `elsewhere`. */
  protected def usage(naming: EnumNaming): Wire

  /** An instance of Shade made with the module's method that takes a naming, in an object whose kebsEnumNaming is `elsewhere`. */
  protected def own(naming: EnumNaming): Wire
  protected def elsewhere: EnumNaming = EnumNaming.uppercase
  // the module's presets, where it has them
  protected def uppercase: Wire = configured(EnumNaming.uppercase)
  protected def lowercase: Wire = configured(EnumNaming.lowercase)
  // the uppercase preset in an object with that kebsEnumNaming
  protected def uppercasePresetIn: Option[EnumNaming => Wire] = None

  protected def writes: Boolean = true
  protected def reads: Boolean  = true
  // false where a name that is not read has no message, as in a path
  protected def explains: Boolean = true

  test("the member of this usage names the entries, whatever the object's kebsEnumNaming is") {
    val kebab = usage(EnumNaming.kebabCase)
    if (writes) kebab.write(Shade.DarkBlue) shouldBe "dark-blue"
    if (reads) {
      kebab.read("dark-blue") shouldBe Right(Shade.DarkBlue)
      kebab.read("DARKBLUE").isLeft shouldBe true
    }
  }

  uppercasePresetIn.foreach { preset =>
    test("a preset names its own usage, whatever the object's kebsEnumNaming is") {
      val uppercaseAmongKebab = preset(EnumNaming.kebabCase)
      if (writes) uppercaseAmongKebab.write(Shade.DarkBlue) shouldBe "DARKBLUE"
      if (reads) {
        uppercaseAmongKebab.read("darkblue") shouldBe Right(Shade.DarkBlue)
        uppercaseAmongKebab.read("dark-blue").isLeft shouldBe true
      }
    }
  }

  test("an instance of one enum that is made with a naming does not use the object's kebsEnumNaming") {
    val kebab = own(EnumNaming.kebabCase)
    if (writes) kebab.write(Shade.DarkBlue) shouldBe "dark-blue"
    if (reads) {
      kebab.read("dark-blue") shouldBe Right(Shade.DarkBlue)
      kebab.read("DARKBLUE").isLeft shouldBe true
    }
  }

  if (writes) {
    test("an entry is written by its name") {
      default.write(Shade.DarkBlue) shouldBe "DarkBlue"
    }

    test("the presets write upper and lower case") {
      uppercase.write(Shade.DarkBlue) shouldBe "DARKBLUE"
      lowercase.write(Shade.DarkBlue) shouldBe "darkblue"
    }

    test("the object's kebsEnumNaming renames what is written") {
      configured(EnumNaming.snakeCase).write(Shade.DarkBlue) shouldBe "dark_blue"
      configured(EnumNaming.screamingSnakeCase).write(Shade.DarkBlue) shouldBe "DARK_BLUE"
      configured(EnumNaming.kebabCase).write(Shade.DarkBlue) shouldBe "dark-blue"
      configured(EnumNaming(Naming.custom(_.reverse))).write(Shade.DarkBlue) shouldBe "eulBkraD"
    }
  }

  if (reads) {
    test("a name is read in any case") {
      default.read("DarkBlue") shouldBe Right(Shade.DarkBlue)
      default.read("darkblue") shouldBe Right(Shade.DarkBlue)
      default.read("DARKBLUE") shouldBe Right(Shade.DarkBlue)
    }

    test("a name that differs from another only in case is read exactly") {
      default.read("Mb") shouldBe Right(Shade.Megabit)
      default.read("MB") shouldBe Right(Shade.Megabyte)
    }

    test("where a naming gives two entries one name, the first is read, in any case, and the message lists the name once") {
      val lower = configured(EnumNaming.lowercase)
      lower.read("mb") shouldBe Right(Shade.Megabit)
      lower.read("MB") shouldBe Right(Shade.Megabit)
      if (explains) lower.read("Purple").left.getOrElse("") should (include("red, darkblue, mb") and not include "mb, mb")
    }

    test("the presets read their case and any other") {
      uppercase.read("DARKBLUE") shouldBe Right(Shade.DarkBlue)
      uppercase.read("DarkBlue") shouldBe Right(Shade.DarkBlue)
      lowercase.read("darkblue") shouldBe Right(Shade.DarkBlue)
      lowercase.read("DarkBlue") shouldBe Right(Shade.DarkBlue)
    }

    test("the object's kebsEnumNaming renames what is read") {
      val snake = configured(EnumNaming.snakeCase)
      snake.read("dark_blue") shouldBe Right(Shade.DarkBlue)
      snake.read("DARK_BLUE") shouldBe Right(Shade.DarkBlue)
      snake.read("DarkBlue").isLeft shouldBe true
      configured(EnumNaming.kebabCase).read("dark-blue") shouldBe Right(Shade.DarkBlue)
    }

    test("a strict naming reads the exact name only") {
      val strict = configured(EnumNaming(Naming.snakeCase, caseInsensitive = false))
      strict.read("dark_blue") shouldBe Right(Shade.DarkBlue)
      strict.read("DARK_BLUE").isLeft shouldBe true
    }

    test("a name that no entry has is not read, and the message lists the names as they are written") {
      val unknown = default.read("Purple")
      unknown.isLeft shouldBe true
      val renamed = configured(EnumNaming.snakeCase).read("Purple")
      renamed.isLeft shouldBe true
      if (explains) {
        unknown.left.getOrElse("") should (include("Purple") and include("Red, DarkBlue, Mb, MB"))
        renamed.left.getOrElse("") should (include("Purple") and include("red, dark_blue"))
      }
    }
  }
}
