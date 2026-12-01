package pl.iterators.kebs.scalacheck

import dotty.tools.dotc.interfaces.{Diagnostic, SimpleReporter}

import java.nio.file.Files
import scala.collection.mutable.ListBuffer
import scala.io.Source

// typeCheckErrors does not see the errors of a non-transparent inline expansion that an implicit search selected
object SnippetCompiler {
  def errors(code: String): List[String] = {
    val dir  = Files.createTempDirectory("kebs-scalacheck")
    val file = dir.resolve("Snippet.scala")
    Files.writeString(file, code)
    val found                    = ListBuffer.empty[String]
    val reporter: SimpleReporter = (d: Diagnostic) => if (d.level == Diagnostic.ERROR) found += d.message
    val classpath                = Source.fromResource("kebs-test-classpath.txt").mkString
    dotty.tools.dotc.Main.process(Array("-classpath", classpath, "-d", dir.toString, file.toString), reporter, null)
    found.toList
  }
}
