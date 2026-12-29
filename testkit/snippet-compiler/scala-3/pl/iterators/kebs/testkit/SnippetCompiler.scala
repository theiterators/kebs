package pl.iterators.kebs.testkit

import dotty.tools.dotc.core.Contexts.Context
import dotty.tools.dotc.interfaces
import dotty.tools.dotc.reporting.{Diagnostic, HideNonSensicalMessages, Reporter, UniqueMessagePositions}

import java.nio.file.{Files, Path}
import java.util.Comparator
import scala.collection.mutable.ListBuffer
import scala.io.Source

// typeCheckErrors does not see the errors of a non-transparent inline expansion that an implicit search selected, and
// strips colour codes, as Diagnostic.message does
object SnippetCompiler {
  def errors(code: String): List[String] = errorsOf(List(code))

  // of the files of one build
  def errorsOf(files: List[String], options: List[String] = Nil): List[String] = compile(files, options)._1

  def warnings(code: String): List[String] = warningsOf(List(code))

  def warningsOf(files: List[String], options: List[String] = Nil): List[String] = {
    val (errors, warnings) = compile(files, options)
    require(errors.isEmpty, s"The snippet does not compile: $errors")
    warnings
  }

  private def compile(files: List[String], options: List[String]): (List[String], List[String]) = {
    val dir = Files.createTempDirectory("kebs-snippet")
    try {
      val paths = files.zipWithIndex.map { case (code, index) =>
        Files.writeString(dir.resolve(if (index == 0) "Snippet.scala" else s"Snippet$index.scala"), code).toString
      }
      val errors    = ListBuffer.empty[String]
      val warnings  = ListBuffer.empty[String]
      val classpath = Source.fromResource("kebs-test-classpath.txt").mkString
      // as the reporters of the compiler and of sbt, which hide a diagnostic at a place that has one already
      val reporter = new Reporter with UniqueMessagePositions with HideNonSensicalMessages {
        // the count of warnings ("2 warnings found") is a warning too, without a position
        def doReport(diagnostic: Diagnostic)(using Context): Unit =
          if (diagnostic.level == interfaces.Diagnostic.ERROR) errors += diagnostic.msg.message
          else if (diagnostic.level == interfaces.Diagnostic.WARNING && diagnostic.pos.exists) warnings += diagnostic.msg.message
      }
      val arguments = List("-color:never", "-deprecation", "-classpath", classpath, "-d", dir.toString) ++ options ++ paths
      dotty.tools.dotc.Main.process(arguments.toArray, reporter)
      (errors.toList, warnings.toList)
    } finally delete(dir)
  }

  private def delete(dir: Path): Unit = {
    val paths = Files.walk(dir)
    try paths.sorted(Comparator.reverseOrder[Path]()).forEach(path => Files.delete(path))
    finally paths.close()
  }
}
