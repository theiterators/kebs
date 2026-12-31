package pl.iterators.kebs.circe

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// of kebs-core, whose tests have no snippet compiler
trait LargeEnumSpec extends AnyFunSuite with Matchers {
  protected val entries: Seq[Int] = 1 to 300

  // the snippet: an object with the enum and a use of it
  protected def errors(body: String): List[String] = {
    var outcome: Either[Throwable, List[String]] = Right(Nil)
    val compilation: Runnable                    = () =>
      outcome =
        try Right(SnippetCompiler.errors(s"import pl.iterators.kebs.core.enums._\nobject Snippet {\n$body\n}"))
        catch { case error: Throwable => Left(error) }
    // the stack that sbt gives the compiler
    val thread = new Thread(null, compilation, "snippet-compiler", 4L * 1024 * 1024)
    thread.start()
    thread.join()
    outcome.fold(error => fail(s"The compiler failed: $error"), identity)
  }
}

class LargeEnumTests extends LargeEnumSpec {
  test("a value enum of 300 objects compiles") {
    errors(s"""
      sealed abstract class Big(val value: Int) extends ValueEnumLikeEntry[Int]
      object Big {
        ${entries.map(n => s"case object C$n extends Big($n)").mkString("\n")}
      }
      val big = implicitly[ValueEnumLike[Int, Big]]""") shouldBe Nil
  }

  test("a sealed type of 300 objects with an entryName, listed in the values of the companion, compiles") {
    errors(s"""
      sealed abstract class Big(val entryName: String)
      object Big {
        ${entries.map(n => s"""case object C$n extends Big("c$n")""").mkString("\n")}
        val values: List[Big] = List(${entries.map(n => s"C$n").mkString(", ")})
      }
      val big = implicitly[EnumLike[Big]]""") shouldBe Nil
  }
}
