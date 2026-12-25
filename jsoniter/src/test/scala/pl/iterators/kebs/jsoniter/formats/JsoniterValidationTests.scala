package pl.iterators.kebs.jsoniter.formats

import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.testkit.validation._

object JsoniterValidationTestDomain {
  final case class Silent(value: Int)               { if (value < 0) throw new IllegalStateException   }
  final case class SilentSpan(start: Int, end: Int) { if (start > end) throw new IllegalStateException }
}

class JsoniterValidationTests extends JsoniterTestBase {
  import JsoniterValidationTestDomain._

  object Protocol extends KebsJsoniter with CaseClass1ToValueClass

  test("a value class's own from decides, also next to CaseClass1ToValueClass") {
    import Protocol._
    roundTrip(Code("abc"), "\"abc\"")(deriveCodec[Code])
    rejected[Code]("\"abcd\"", "not three letters")(deriveCodec[Code])
    rejected[Map[Code, Int]]("""{"abcd":1}""", "not three letters")(deriveCodec[Map[Code, Int]])
  }

  test("a rejecting apply is a decoding error") {
    import Protocol._
    rejected[Positive]("0", "not positive")(deriveCodec[Positive])
  }

  test("a case class whose constructor rejects the fields is a decoding error") {
    import Protocol._
    rejected[Span]("""{"start":2,"end":1}""", "start after end")(deriveCodec[Span])
    rejected[HasSpan]("""{"span":{"start":2,"end":1},"codes":[]}""", "start after end")(deriveCodec[HasSpan])
    roundTrip(HasSpan(Span(1, 2), List(Code("abc"))), """{"span":{"start":1,"end":2},"codes":["abc"]}""")(deriveCodec[HasSpan])
  }

  test("a from or a decodeEither that throws is a decoding error, also in a key") {
    import Protocol._
    rejected[Throwing]("\"x\"", "from threw")(deriveCodec[Throwing])
    rejected[ThrowingConverted]("\"x\"", "decodeEither threw")(deriveCodec[ThrowingConverted])
    rejected[Map[Throwing, Int]]("""{"x":1}""", "from threw")(deriveCodec[Map[Throwing, Int]])
    rejected[Map[ThrowingConverted, Int]]("""{"x":1}""", "decodeEither threw")(deriveCodec[Map[ThrowingConverted, Int]])
  }

  test("a rejection without a message is reported by the exception's class") {
    import Protocol._
    rejected[Silent]("-1", "java.lang.IllegalStateException")(deriveCodec[Silent])
    rejected[SilentSpan]("""{"start":2,"end":1}""", "java.lang.IllegalStateException")(deriveCodec[SilentSpan])
  }
}
