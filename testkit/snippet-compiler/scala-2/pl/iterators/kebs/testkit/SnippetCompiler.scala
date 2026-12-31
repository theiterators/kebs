package pl.iterators.kebs.testkit

import java.nio.file.{Files, Path}
import java.util.Comparator
import scala.io.Source
import scala.reflect.internal.util.BatchSourceFile
import scala.tools.nsc.reporters.StoreReporter
import scala.tools.nsc.{Global, Settings}

// assertDoesNotCompile does not tell why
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
      val settings = new Settings()
      settings.classpath.value = Source.fromResource("kebs-test-classpath.txt").mkString
      settings.deprecation.value = true
      settings.outputDirs.setSingleOutput(dir.toString)
      settings.processArguments(options, processAll = true)
      val reporter = new StoreReporter(settings)
      val global   = new Global(settings, reporter)
      val sources  = files.zipWithIndex.map { case (code, index) =>
        new BatchSourceFile(if (index == 0) "Snippet.scala" else s"Snippet$index.scala", code)
      }
      new global.Run().compileSources(sources)
      val found = reporter.infos.toList
      (found.filter(_.severity == reporter.ERROR).map(_.msg), found.filter(_.severity == reporter.WARNING).map(_.msg))
    } finally delete(dir)
  }

  private def delete(dir: Path): Unit = {
    val paths = Files.walk(dir)
    try paths.sorted(Comparator.reverseOrder[Path]()).forEach(path => Files.delete(path))
    finally paths.close()
  }
}
