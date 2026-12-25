package pl.iterators.kebs.scalacheck

import scala.io.Source
import scala.reflect.internal.util.BatchSourceFile
import scala.tools.nsc.reporters.StoreReporter
import scala.tools.nsc.{Global, Settings}

// assertDoesNotCompile does not tell why
object SnippetCompiler {
  def errors(code: String): List[String] = compile(code)._1

  def warnings(code: String): List[String] = {
    val (errors, warnings) = compile(code)
    require(errors.isEmpty, s"The snippet does not compile: $errors")
    warnings
  }

  private def compile(code: String): (List[String], List[String]) = {
    val settings = new Settings()
    settings.classpath.value = Source.fromResource("kebs-test-classpath.txt").mkString
    settings.deprecation.value = true
    settings.outputDirs.setSingleOutput(java.nio.file.Files.createTempDirectory("kebs-scalacheck").toString)
    val reporter = new StoreReporter(settings)
    val global   = new Global(settings, reporter)
    new global.Run().compileSources(List(new BatchSourceFile("Snippet.scala", code)))
    val found = reporter.infos.toList
    (found.filter(_.severity == reporter.ERROR).map(_.msg), found.filter(_.severity == reporter.WARNING).map(_.msg))
  }
}
