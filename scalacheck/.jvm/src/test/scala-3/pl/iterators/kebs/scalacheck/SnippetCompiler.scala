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
  def errors(code: String): List[String] = {
    val dir       = Files.createTempDirectory("kebs-scalacheck")
    val file      = Files.writeString(dir.resolve("Snippet.scala"), code)
    val found     = ListBuffer.empty[String]
    val classpath = Source.fromResource("kebs-test-classpath.txt").mkString
    val reporter  = new Reporter {
      def doReport(diagnostic: Diagnostic)(using Context): Unit =
        if (diagnostic.level == interfaces.Diagnostic.ERROR) found += diagnostic.msg.message
    }
    dotty.tools.dotc.Main.process(Array("-color:never", "-classpath", classpath, "-d", dir.toString, file.toString), reporter)
    found.toList
  }
}
