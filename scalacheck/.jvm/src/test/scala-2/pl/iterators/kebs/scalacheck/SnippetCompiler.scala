package pl.iterators.kebs.scalacheck

import scala.io.Source
import scala.reflect.internal.util.BatchSourceFile
import scala.tools.nsc.reporters.StoreReporter
import scala.tools.nsc.{Global, Settings}

// assertDoesNotCompile does not tell why
object SnippetCompiler {
  def errors(code: String): List[String] = {
    val settings = new Settings()
    settings.classpath.value = Source.fromResource("kebs-test-classpath.txt").mkString
    settings.outputDirs.setSingleOutput(java.nio.file.Files.createTempDirectory("kebs-scalacheck").toString)
    val reporter = new StoreReporter(settings)
    val global   = new Global(settings, reporter)
    new global.Run().compileSources(List(new BatchSourceFile("Snippet.scala", code)))
    reporter.infos.toList.filter(_.severity == reporter.ERROR).map(_.msg)
  }
}
