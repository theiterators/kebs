package pl.iterators.kebs.circe

import dotty.tools.dotc.core.Contexts.Context
import dotty.tools.dotc.interfaces
import dotty.tools.dotc.reporting.{Diagnostic, Reporter}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import java.nio.file.Files
import scala.collection.mutable.ListBuffer
import scala.io.Source

// typeCheckErrors and Diagnostic.message strip colour codes, the compiler's console output does not
class CirceErrorMessagesTests extends AnyFunSuite with Matchers {
  private val snippet = """
    import io.circe.{Decoder, Encoder}
    import pl.iterators.kebs.core.valueclasses.ValueClass
    object Snippet {
      object P extends pl.iterators.kebs.circe.KebsCirce
      import P._
      final case class Upload(name: String, content: java.io.InputStream)
      final case class Span private (from: Int, to: Int)
      final case class Badge private (value: String) derives ValueClass
      final case class Two(a: Int, b: Int)
      object Enums extends pl.iterators.kebs.enums.KebsEnum with pl.iterators.kebs.enumeratum.KebsEnumeratum
      enum Mixed { case A; case B(n: Int) }
      sealed trait Entry extends enumeratum.EnumEntry
      object Entry { final case class Numbered(n: Int) extends Entry }
      val missing     = Encoder[Upload]
      val unbuildable = Decoder[Span]
      val valueClass  = Encoder[Badge]
      val notOne      = ValueClass.derived[Two]
      val tuple       = Decoder[(Int, java.io.InputStream)]
      val underivable = deriveDecoder[java.io.InputStream]
      val enumCases   = Enums.kebsEnumScala[Mixed]
      val enumEntries = Enums.enumLikeFromEnumeratum[Entry]
    }"""

  private lazy val errors: List[String] = {
    val dir       = Files.createTempDirectory("kebs-circe-errors")
    val file      = Files.writeString(dir.resolve("Snippet.scala"), snippet)
    val found     = ListBuffer.empty[String]
    val classpath = Source.fromResource("kebs-test-classpath.txt").mkString
    val reporter  = new Reporter {
      def doReport(diagnostic: Diagnostic)(using Context): Unit =
        if (diagnostic.level == interfaces.Diagnostic.ERROR) found += diagnostic.msg.message
    }
    dotty.tools.dotc.Main.process(Array("-color:never", "-classpath", classpath, "-d", dir.toString, file.toString), reporter)
    found.toList
  }

  test("errors have no colour codes") {
    errors should have size 8
    all(errors) should not include "\u001b"
  }

  test("a missing instance: which, what needs it, and what to do") {
    errors.head should include("No io.circe.Encoder[java.io.InputStream] in scope")
    errors.head should include("the field content of Snippet.Upload needs it")
    errors.head should include("define or import an implicit io.circe.Encoder[java.io.InputStream]")
    errors.head should not include "pekko"
  }

  test("a tuple without a codec of circe's own") {
    val List(tuple) = errors.filter(_.contains("scala.Tuple2")): @unchecked
    tuple should startWith("No io.circe.Decoder[scala.Tuple2[scala.Int, java.io.InputStream]] in scope. Kebs derives one only for")
    tuple should endWith("or one for the type argument that has none")
  }

  test("a type that cannot be built here: one wording, with the instance to define instead") {
    val List(caseClass, valueClass) = errors.filter(_.contains("cannot be built here")): @unchecked
    caseClass should (include("Snippet.Span") and include("define an implicit io.circe.Decoder[Snippet.Span]"))
    valueClass should include("Snippet.Badge")
    valueClass should include("define an implicit pl.iterators.kebs.core.valueclasses.ValueClassLike[Snippet.Badge, java.lang.String]")
    all(errors) should not include "Mirror"
  }
}
