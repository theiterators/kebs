package kebstest

import org.scalatest.Assertion
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// The error is reported after the types are checked, where `shouldNot typeCheck` does not see it: the snippets are compiled.
// Of the test kit: Color is an Enumeratum enum, Priority a scala.Enumeration, Level and Grade are value enums of Int and of
// String, and Size has a name and a value. Mood, of the snippet, has a reader and a writer in its companion.
trait PureConfigEnumRequiredSnippets extends Matchers {
  protected val Main   = "KebsPureConfig"
  protected val Names  = s"$Main with KebsPureConfigEnums"
  protected val Values = s"$Main with KebsPureConfigValueEnums"
  protected val Both   = s"$Names with KebsPureConfigValueEnums"

  protected val model = "pl.iterators.kebs.testkit.model"

  protected def noEnumReader(of: String): String =
    s"No ConfigReader of the enum $of in scope or in its companion: mix in KebsPureConfigEnums to read it by its name, or KebsPureConfigValueEnums if it is a value enum, or import from an object that does, or define or import an implicit ConfigReader of it"
  protected def noEnumWriter(of: String): String =
    s"No ConfigWriter of the enum $of in scope or in its companion: mix in KebsPureConfigEnums to write it by its name, or KebsPureConfigValueEnums if it is a value enum, or import from an object that does, or define or import an implicit ConfigWriter of it"
  protected def noValueEnumReader(of: String): String =
    s"No ConfigReader of the value enum $of in scope or in its companion: mix in KebsPureConfigValueEnums to read it by its value, which has to have a ConfigReader, or import from an object that does, or define or import an implicit ConfigReader of it"
  protected def noValueEnumWriter(of: String): String =
    s"No ConfigWriter of the value enum $of in scope or in its companion: mix in KebsPureConfigValueEnums to write it by its value, which has to have a ConfigWriter, or import from an object that does, or define or import an implicit ConfigWriter of it"

  protected val enumeratumModule = "import pureconfig.module.enumeratum._"

  protected def definitions: String = ""

  // imports: at the top of the file; inner: next to the import of the object
  protected def errors(traits: String, body: String, imports: String = "", inner: String = ""): List[String] =
    SnippetCompiler.errors(s"""
    import pl.iterators.kebs.core.enums.ValueEnumLikeEntry
    import pl.iterators.kebs.pureconfig.KebsPureConfig
    import pl.iterators.kebs.pureconfig.enums.{KebsPureConfigEnums, KebsPureConfigValueEnums}
    import pl.iterators.kebs.testkit.model._
    import pureconfig.{ConfigReader, ConfigSource, ConfigWriter}
    import pureconfig.generic.semiauto._
    $imports
    object Snippet {
      sealed trait Mood extends enumeratum.EnumEntry
      object Mood extends enumeratum.Enum[Mood] {
        case object Calm extends Mood
        val values = findValues
        implicit val reader: ConfigReader[Mood] = ConfigReader.fromString(_ => Right(Calm))
        implicit val writer: ConfigWriter[Mood] = ConfigWriter.toString(_ => "calm")
      }
      $definitions
      object P extends $traits
      import P._
      $inner
      $body
    }""")

  protected def compiles(traits: String, body: String, imports: String = "", inner: String = ""): Assertion =
    errors(traits, body, imports, inner) shouldBe Nil

  protected def reports(message: String)(traits: String, body: String, imports: String = "", inner: String = ""): Assertion =
    errors(traits, body, imports, inner) shouldBe List(message)
}
