package pl.iterators.kebs.doobie

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import org.typelevel.doobie.util.invariant.InvalidValue
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.doobie.H2.read
import pl.iterators.kebs.testkit.validation._

class DoobieValidationTests extends AnyFunSuite with Matchers with KebsDoobie with CaseClass1ToValueClass {
  test("a value class's own from decides") {
    read[Code]("'abc'", "varchar(8)") shouldBe Code("abc")
    intercept[InvalidValue[?, ?]](read[Code]("'abcd'", "varchar(8)")).getMessage should include("not three letters")
  }

  test("a rejecting apply is an InvalidValue") {
    intercept[InvalidValue[?, ?]](read[Positive]("0", "int")).getMessage should include("not positive")
  }

  test("an InstanceConverter's decodeEither decides") {
    implicit val converter: InstanceConverter[Span, String] = new InstanceConverter[Span, String] {
      def encode(obj: Span): String                                  = s"${obj.start}-${obj.end}"
      def decode(value: String): Span                                = Span(0, 0)
      override def decodeEither(value: String): Either[String, Span] = Left("no spans")
    }
    intercept[InvalidValue[?, ?]](read[Span]("'1-2'", "varchar(8)")).getMessage should include("no spans")
  }

  test("a from or a decodeEither that throws is an InvalidValue") {
    intercept[InvalidValue[?, ?]](read[Throwing]("'x'", "varchar(8)")).getMessage should include("from threw")
    intercept[InvalidValue[?, ?]](read[ThrowingConverted]("'x'", "varchar(8)")).getMessage should include("decodeEither threw")
  }
}
