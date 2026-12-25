package pl.iterators.kebs.scalacheck

import dotty.tools.dotc.core.Contexts.Context
import dotty.tools.dotc.interfaces
import dotty.tools.dotc.reporting.{Diagnostic, Reporter}

import java.nio.file.Files
import scala.collection.mutable.ListBuffer
import scala.io.Source

// typeCheckErrors does not see the errors of a non-transparent inline expansion that an implicit search selected, and
// strips colour codes, as Diagnostic.message does
object SnippetCompiler {
  def errors(code: String): List[String] = compile(code)._1

  def warnings(code: String): List[String] = {
    val (errors, warnings) = compile(code)
    require(errors.isEmpty, s"The snippet does not compile: $errors")
    warnings
  }

  private def compile(code: String): (List[String], List[String]) = {
    val dir       = Files.createTempDirectory("kebs-scalacheck")
    val file      = Files.writeString(dir.resolve("Snippet.scala"), code)
    val errors    = ListBuffer.empty[String]
    val warnings  = ListBuffer.empty[String]
    val classpath = Source.fromResource("kebs-test-classpath.txt").mkString
    val reporter  = new Reporter {
      // the count of warnings ("2 warnings found") is a warning too, without a position
      def doReport(diagnostic: Diagnostic)(using Context): Unit =
        if (diagnostic.level == interfaces.Diagnostic.ERROR) errors += diagnostic.msg.message
        else if (diagnostic.level == interfaces.Diagnostic.WARNING && diagnostic.pos.exists) warnings += diagnostic.msg.message
    }
    dotty.tools.dotc.Main
      .process(Array("-color:never", "-deprecation", "-classpath", classpath, "-d", dir.toString, file.toString), reporter)
    (errors.toList, warnings.toList)
  }
}
