package kebstest

import org.scalatest.funsuite.AnyFunSuite

// what both compilers say of the same code; a field of a class with a derived reader is in the suites of each
class PureConfigEnumRequiredTests extends AnyFunSuite with PureConfigEnumRequiredSnippets {
  private val ownColor = "implicit val own: ConfigReader[Color] = ConfigReader.fromString(_ => Right(Color.Red))"

  test("an enum has no reader and no writer without the trait for enums, and the error names the trait and the enum") {
    reports(noEnumReader(s"$model.Color"))(Main, "val r = implicitly[ConfigReader[Color]]")
    reports(noEnumWriter(s"$model.Color"))(Main, "val w = implicitly[ConfigWriter[Color]]")
    reports(noEnumReader(s"$model.Priority.Value"))(Main, "val r = implicitly[ConfigReader[Priority.Value]]")
    reports(noEnumReader(s"$model.Color"))(Main, "val r = implicitly[ConfigReader[Option[Color]]]")
  }

  test("every place that asks for one is reported") {
    errors(
      Main,
      "val a = implicitly[ConfigReader[Color]]; val b = implicitly[ConfigWriter[Color]]; val c = implicitly[ConfigReader[Level]]"
    ) shouldBe List(noEnumReader(s"$model.Color"), noEnumWriter(s"$model.Color"), noValueEnumReader(s"$model.Level"))
  }

  test("so it is with the import of kebs 2, which is KebsPureConfig") {
    val kebs2 = "import pl.iterators.kebs.pureconfig._"
    reports(noEnumReader(s"$model.Color"))("AnyRef", "val r = implicitly[ConfigReader[Color]]", inner = kebs2)
    compiles("AnyRef", "val r = implicitly[ConfigReader[Mood]]", inner = kebs2)
  }

  test("it has none with the trait for value enums alone") {
    reports(noEnumReader(s"$model.Color"))(Values, "val r = implicitly[ConfigReader[Color]]")
  }

  test("a value enum has none without the trait for value enums, which the error names") {
    reports(noValueEnumReader(s"$model.Level"))(Main, "val r = implicitly[ConfigReader[Level]]")
    reports(noValueEnumWriter(s"$model.Level"))(Main, "val w = implicitly[ConfigWriter[Level]]")
    reports(noValueEnumWriter(s"$model.Grade"))(Main, "val w = implicitly[ConfigWriter[Grade]]")
    reports(noValueEnumReader(s"$model.Level"))(Names, "val r = implicitly[ConfigReader[Level]]")
  }

  test("a value enum whose value has no reader is reported with the trait as well") {
    val odd = """final class Plain
                 sealed abstract class Odd(val value: Plain) extends ValueEnumLikeEntry[Plain]
                 object Odd { case object One extends Odd(new Plain) }"""
    reports(noValueEnumReader("Snippet.Odd"))(Both, s"$odd; val r = implicitly[ConfigReader[Odd]]")
  }

  test("an entry with a name and a value is reported as an enum, and either trait is enough") {
    reports(noEnumReader(s"$model.Size"))(Main, "val r = implicitly[ConfigReader[Size]]")
    compiles(Names, "val r = implicitly[ConfigReader[Size]]")
    compiles(Values, "val r = implicitly[ConfigReader[Size]]")
  }

  test("instances in the companion of the enum need no trait") {
    compiles(Main, "val r = implicitly[ConfigReader[Mood]]")
    compiles(Main, "val w = implicitly[ConfigWriter[Mood]]")
    compiles(Main, "final case class S(mood: Mood); val r = deriveReader[S]; val w = deriveWriter[S]")
    compiles(Both, "val r = implicitly[ConfigReader[Mood]]")
  }

  test("a reader of your own in scope needs no trait") {
    compiles(Main, s"$ownColor; val r = implicitly[ConfigReader[Color]]")
    compiles(Main, s"$ownColor; final case class S(color: Color); val r = deriveReader[S]")
    compiles(Main, s"object Own { $ownColor }; import Own._; val r = implicitly[ConfigReader[Color]]")
    compiles(Main, s"object Outer { $ownColor; object Inner { import P._; val r = implicitly[ConfigReader[Color]] } }")
  }

  test("nor does one of your own for every enum") {
    compiles(
      Main,
      "implicit def own[E <: enumeratum.EnumEntry]: ConfigReader[E] = ConfigReader.fromString(_ => Left(null)); val r = implicitly[ConfigReader[Color]]"
    )
    compiles(
      Main,
      "implicit def own[E](implicit e: pl.iterators.kebs.core.enums.EnumLike[E]): ConfigReader[E] = ConfigReader.fromString(_ => Left(null)); val r = implicitly[ConfigReader[Color]]"
    )
  }

  test("with pureconfig-enumeratum imported an enum needs no trait") {
    for ((imports, inner) <- List((enumeratumModule, ""), ("", enumeratumModule))) {
      compiles(Main, "val r = implicitly[ConfigReader[Color]]", imports, inner)
      compiles(Main, "val w = implicitly[ConfigWriter[Color]]", imports, inner)
      compiles(Main, "final case class S(color: Color); val r = deriveReader[S]", imports, inner)
      compiles(Main, "val r = implicitly[ConfigReader[Level]]", imports, inner)
      compiles(Both, "val r = implicitly[ConfigReader[Color]]", imports, inner)
    }
  }

  test("with the enum traits enums compile") {
    compiles(
      Both,
      "val a = implicitly[ConfigReader[Color]]; val b = implicitly[ConfigReader[Level]]; val c = implicitly[ConfigWriter[Color]]; " +
        "val d = implicitly[ConfigWriter[Level]]; final case class S(color: Color, level: Level); val r = deriveReader[S]"
    )
    compiles(
      Main,
      "object Enums extends KebsPureConfigEnums with KebsPureConfigValueEnums; import Enums._; " +
        "val a = implicitly[ConfigReader[Color]]; val b = implicitly[ConfigReader[Level]]"
    )
  }

  test("a class without enums compiles") {
    compiles(
      Main,
      "final case class S(a: Int, b: String, c: List[Int], d: Option[Double]); val r = deriveReader[S]; val w = deriveWriter[S]"
    )
  }

  test("what is no enum is not reported") {
    val found = errors(Main, "final class Plain; val r = implicitly[ConfigReader[Plain]]")
    found should have size 1
    found.head should include("pureconfig.ConfigReader[Snippet.Plain]")
    found.head should not include "KebsPureConfig"
  }
}
