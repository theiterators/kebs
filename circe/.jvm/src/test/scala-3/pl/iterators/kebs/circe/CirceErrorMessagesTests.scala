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
    import pl.iterators.kebs.core.macros.ValueClass
    object Snippet {
      object P extends pl.iterators.kebs.circe.KebsCirce
      import P._
      final case class Upload(name: String, content: java.io.InputStream)
      final case class Span private (from: Int, to: Int)
      final case class Badge private (value: String) derives ValueClass
      final case class Two(a: Int, b: Int)
      val missing     = Encoder[Upload]
      val unbuildable = Decoder[Span]
      val valueClass  = Encoder[Badge]
      val notOne      = ValueClass.derived[Two]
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
    errors should have size 4
    all(errors) should not include "\u001b"
  }
}
