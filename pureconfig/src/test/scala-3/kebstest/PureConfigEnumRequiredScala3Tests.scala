package kebstest

import org.scalatest.funsuite.AnyFunSuite

class PureConfigEnumRequiredScala3Tests extends AnyFunSuite with PureConfigEnumRequiredSnippets {
  override protected def definitions: String = """
      enum Mode { case Fast, Safe }
      enum Tone derives ConfigReader { case Warm, IceCold }
      enum Pitch derives pureconfig.generic.derivation.EnumConfigReader { case High, VeryLow }
      enum Cmd { case Stop; case Go(speed: Int) }
  """

  test("a field of a class that derives ConfigReader is reported as the enum by itself is") {
    reports(noEnumReader("Snippet.Mode"))(Main, "val r = summon[ConfigReader[Mode]]")
    reports(noEnumReader("Snippet.Mode"))(Main, "final case class S(mode: Mode) derives ConfigReader")
    reports(noEnumReader(s"$model.Color"))(Main, "final case class S(color: Color) derives ConfigReader")
    reports(noEnumReader("Snippet.Mode"))(Main, "final case class S(modes: List[Mode], maybe: Option[Mode]) derives ConfigReader")
    reports(noValueEnumReader(s"$model.Level"))(Main, "final case class S(level: Level) derives ConfigReader")
    reports(noEnumReader(s"$model.Color"))(Values, "final case class S(color: Color) derives ConfigReader")
    reports(noValueEnumReader(s"$model.Level"))(Names, "final case class S(level: Level) derives ConfigReader")
  }

  test("so it is with deriveReader and deriveWriter") {
    reports(noEnumReader("Snippet.Mode"))(Main, "final case class S(mode: Mode); given ConfigReader[S] = deriveReader[S]")
    reports(noEnumWriter(s"$model.Color"))(Main, "final case class S(color: Color); val w = deriveWriter[S]")
    reports(noEnumReader(s"$model.Color"))(Main, "final case class S(byName: Map[String, Color]); val r = deriveReader[S]")
    reports(noValueEnumWriter(s"$model.Level"))(Main, "final case class S(level: Level); val w = deriveWriter[S]")
  }

  test("without KebsPureConfig the enum is PureConfig's sealed hierarchy") {
    compiles("AnyRef", "final case class S(mode: Mode) derives ConfigReader")
  }

  test("of the enums of a class the first is reported") {
    reports(noEnumReader(s"$model.Color"))(Main, "final case class S(color: Color, level: Level) derives ConfigReader")
    reports(noValueEnumReader(s"$model.Level"))(Main, "final case class S(level: Level, color: Color) derives ConfigReader")
    reports(noEnumReader(s"$model.Color"))(Main, "final case class S(color: Color, level: Level); val r = deriveReader[S]")
  }

  test("every class is reported") {
    errors(
      Main,
      "final case class A(color: Color) derives ConfigReader; final case class B(color: Color, mode: Mode) derives ConfigReader"
    ) shouldBe List(noEnumReader(s"$model.Color"), noEnumReader(s"$model.Color"))
  }

  test("the companion of the class reports as an imported object does") {
    reports(noEnumReader(s"$model.Color"))(
      "AnyRef",
      "final case class T(color: Color) derives ConfigReader; object T extends KebsPureConfig"
    )
    compiles("AnyRef", "final case class T(color: Color) derives ConfigReader; object T extends KebsPureConfig with KebsPureConfigEnums")
  }

  test("an enum field with an instance compiles in a class that derives ConfigReader") {
    compiles(Main, "final case class S(mood: Mood) derives ConfigReader")
    compiles(
      Main,
      "given ConfigReader[Mode] = ConfigReader.fromString(_ => Right(Mode.Fast)); final case class S(mode: Mode) derives ConfigReader"
    )
    compiles(Main, "final case class S(color: Color) derives ConfigReader", enumeratumModule)
    compiles(Main, "final case class S(color: Color) derives ConfigReader", inner = enumeratumModule)
    compiles(Both, "final case class S(mode: Mode, color: Color, level: Level, modes: List[Mode]) derives ConfigReader")
  }

  test("an enum that derives its reader needs no trait") {
    compiles(Main, "val r = summon[ConfigReader[Tone]]")
    compiles(Main, "final case class S(tone: Tone) derives ConfigReader")
    compiles(Main, "val r = summon[ConfigReader[Pitch]]")
    compiles(Main, "final case class S(pitch: Pitch) derives ConfigReader")
    compiles(Main, "enum Pace derives ConfigReader { case Slow, Quick }; final case class S(pace: Pace) derives ConfigReader")
    compiles(
      Main,
      "enum Pace derives pureconfig.generic.derivation.EnumConfigReader { case Slow, Quick }; final case class S(pace: Pace) derives ConfigReader"
    )
  }

  test("an enum that is to be read as a sealed hierarchy has a derived reader of its own") {
    compiles(Main, "given ConfigReader[Mode] = ConfigReader.derived; final case class S(mode: Mode) derives ConfigReader")
  }

  test("a sealed hierarchy that is no enum compiles") {
    compiles(Main, "given ConfigReader[Shape] = ConfigReader.derived")
    compiles(Main, "final case class S(shape: Shape) derives ConfigReader")
    compiles(Main, "final case class S(cmd: Cmd) derives ConfigReader")
  }

  test("a class without enums that derives ConfigReader compiles") {
    compiles(Main, "final case class S(a: Int, b: String, id: Id, c: List[Int]) derives ConfigReader")
  }

  test("an export of the object is as an import of it") {
    compiles(Names, "object Scope { export P.*; val r = summon[ConfigReader[Color]]; val w = summon[ConfigWriter[Color]] }")
    compiles(Names, "object Scope { export P.*; final case class S(color: Color) derives ConfigReader }")
    compiles(Both, "object Scope { export P.*; final case class S(color: Color, level: Level, size: Size) derives ConfigReader }")
    compiles(Values, "object Scope { export P.*; val r = summon[ConfigReader[Level]]; val w = summon[ConfigWriter[Level]] }")
    compiles(Main, "object Scope { export P.*; final case class S(mood: Mood) derives ConfigReader }")
    reports(noEnumReader(s"$model.Color"))(Main, "object Scope { export P.*; final case class S(color: Color) derives ConfigReader }")
    reports(noValueEnumReader(s"$model.Level"))(
      Names,
      "object Scope { export P.*; final case class S(level: Level) derives ConfigReader }"
    )
  }

  test("two imported objects that both extend KebsPureConfig report as one does") {
    val second = "object Q extends KebsPureConfig; import Q._"
    reports(noEnumReader(s"$model.Color"))(Main, "val r = summon[ConfigReader[Color]]", inner = second)
    reports(noEnumReader(s"$model.Color"))(Main, "final case class S(color: Color) derives ConfigReader", inner = second)
    compiles(Main, "val r = summon[ConfigReader[Mood]]", inner = second)
  }
}
