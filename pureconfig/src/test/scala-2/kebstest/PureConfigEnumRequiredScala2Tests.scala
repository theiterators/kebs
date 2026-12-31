package kebstest

import org.scalatest.funsuite.AnyFunSuite

class PureConfigEnumRequiredScala2Tests extends AnyFunSuite with PureConfigEnumRequiredSnippets {
  override protected def definitions: String = """
      sealed trait Tone extends enumeratum.EnumEntry
      object Tone extends enumeratum.Enum[Tone] {
        case object Warm extends Tone
        case object IceCold extends Tone
        val values = findValues
        implicit val reader: ConfigReader[Tone] = deriveEnumerationReader[Tone]
      }
  """

  // shapeless types the instances of the fields again: the definition that names the enum loses its annotation, and what it
  // refers to is reported
  private val NoEnumInstance =
    "No ConfigReader or ConfigWriter of an enum in scope or in its companion: mix in KebsPureConfigEnums to read and write it by its name, or KebsPureConfigValueEnums if it is a value enum, or import from an object that does, or define or import an implicit ConfigReader or ConfigWriter of it"

  private val auto = "import pureconfig.generic.auto._"

  private def loading(fields: String): String = s"""final case class S($fields); val r = ConfigSource.string("").load[S]"""

  test("a field of a class whose reader is derived is reported with a text that does not name the enum") {
    reports(NoEnumInstance)(Main, "final case class S(color: Color); val r = deriveReader[S]")
    reports(NoEnumInstance)(Main, "final case class S(color: Color); val w = deriveWriter[S]")
    reports(NoEnumInstance)(Main, "final case class S(colors: List[Color]); val r = deriveReader[S]")
    reports(NoEnumInstance)(Main, "final case class S(maybe: Option[Color], byName: Map[String, Color]); val r = deriveReader[S]")
    reports(NoEnumInstance)(Main, "final case class S(level: Level); val r = deriveReader[S]")
    reports(NoEnumInstance)(Main, "final case class S(level: Level); val w = deriveWriter[S]")
    reports(NoEnumInstance)(Values, "final case class S(color: Color); val r = deriveReader[S]")
    reports(NoEnumInstance)(Names, "final case class S(level: Level); val r = deriveReader[S]")
  }

  test("so it is with pureconfig.generic.auto") {
    reports(NoEnumInstance)(Main, loading("color: Color"), auto)
    reports(NoEnumInstance)(Main, loading("colors: List[Color]"), auto)
    reports(NoEnumInstance)(Main, loading("level: Level"), auto)
    reports(noEnumReader(s"$model.Color"))(Main, "val r = implicitly[ConfigReader[Color]]", auto)
  }

  test("without KebsPureConfig the enum is PureConfig's sealed hierarchy") {
    compiles("AnyRef", loading("color: Color"), auto)
  }

  // one error at one place: the derivation is one expansion
  test("a class with an enum and a value enum is reported once") {
    reports(NoEnumInstance)(Main, loading("color: Color, level: Level"), auto)
    reports(NoEnumInstance)(Main, "final case class S(color: Color, level: Level); val r = deriveReader[S]")
  }

  test("every class is reported") {
    errors(
      Main,
      "final case class A(color: Color); final case class B(level: Level); val a = deriveReader[A]; val b = deriveReader[B]"
    ) shouldBe List(NoEnumInstance, NoEnumInstance)
  }

  test("the companion of the class reports as an imported object does") {
    reports(NoEnumInstance)(
      "AnyRef",
      "final case class T(color: Color); object T extends KebsPureConfig { implicit val reader: ConfigReader[T] = deriveReader[T] }"
    )
    compiles(
      "AnyRef",
      "final case class T(color: Color); object T extends KebsPureConfig with KebsPureConfigEnums { implicit val reader: ConfigReader[T] = deriveReader[T] }"
    )
  }

  test("an enum field with an instance compiles with pureconfig.generic.auto") {
    compiles(Main, loading("mood: Mood"), auto)
    compiles(Main, loading("color: Color"), s"$auto; $enumeratumModule")
    compiles(Both, loading("color: Color, level: Level"), auto)
  }

  test("an enum with deriveEnumerationReader in its companion needs no trait") {
    compiles(Main, "val r = implicitly[ConfigReader[Tone]]")
    compiles(Main, "final case class S(tone: Tone); val r = deriveReader[S]")
    compiles(Main, loading("tone: Tone"), auto)
    compiles(
      Main,
      """sealed trait Pace extends enumeratum.EnumEntry
         object Pace extends enumeratum.Enum[Pace] {
           case object Slow extends Pace
           val values = findValues
           implicit val reader: ConfigReader[Pace] = deriveEnumerationReader[Pace]
         }
         val r = implicitly[ConfigReader[Pace]]"""
    )
  }

  test("an enum that is to be read as a sealed hierarchy has a derived reader of its own") {
    compiles(Main, s"implicit val own: ConfigReader[Color] = deriveReader[Color]; ${loading("color: Color")}", auto)
  }

  test("a sealed hierarchy that is no enum compiles") {
    compiles(Main, """val r = ConfigSource.string("").load[Shape]""", auto)
    compiles(Main, loading("shape: Shape"), auto)
    compiles(
      Main,
      "implicit val circle: ConfigReader[Circle] = deriveReader[Circle]; implicit val empty: ConfigReader[Empty.type] = deriveReader[Empty.type]; val r = deriveReader[Shape]"
    )
    compiles(
      Main,
      """sealed trait Cmd extends enumeratum.EnumEntry
         case object Stop extends Cmd
         final case class Go(speed: Int) extends Cmd
         val r = ConfigSource.string("").load[Cmd]""",
      auto
    )
  }

  test("a class without enums compiles with pureconfig.generic.auto") {
    compiles(Main, loading("a: Int, b: String, id: Id"), auto)
  }

  // Implicits that two wildcard imports bring in under one name are not eligible: the instances of KebsPureConfig, and what
  // reports an enum with them.
  test("two imported objects that both extend KebsPureConfig leave an enum to PureConfig") {
    val second = "object Q extends KebsPureConfig; import Q._"
    errors(Main, "val r = implicitly[ConfigReader[Color]]", inner = second) shouldBe
    List(s"could not find implicit value for parameter e: pureconfig.ConfigReader[$model.Color]")
    errors(Main, "final case class S(color: Color); val r = deriveReader[S]", inner = second) shouldBe
    List("could not find Lazy implicit value of type pureconfig.generic.DerivedConfigReader[Snippet.S]")
    // derived as a sealed hierarchy
    compiles(Main, loading("color: Color"), auto, second)
    compiles(Main, "val r = implicitly[ConfigReader[Mood]]", inner = second)
  }
}
