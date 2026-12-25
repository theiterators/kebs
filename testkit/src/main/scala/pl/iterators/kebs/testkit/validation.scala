package pl.iterators.kebs.testkit

import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.macros.ValueClassLike

object validation {
  // apply accepts anything; only the hand-written `from` checks
  final case class Code(value: String)
  object Code {
    implicit val valueClassLike: ValueClassLike[Code, String] =
      new ValueClassLike[Code, String](Code(_), _.value, s => if (s.length == 3) Right(Code(s)) else Left("not three letters"))
  }

  final case class Positive(value: Int) { require(value > 0, "not positive") }

  // their hand-written checks throw where they should answer with a Left
  final case class Throwing(value: String)
  object Throwing {
    implicit val valueClassLike: ValueClassLike[Throwing, String] =
      new ValueClassLike[Throwing, String](Throwing(_), _.value, _ => throw new IllegalStateException("from threw"))
  }
  final class ThrowingConverted(val value: String)
  object ThrowingConverted {
    implicit val converter: InstanceConverter[ThrowingConverted, String] = new InstanceConverter[ThrowingConverted, String] {
      def encode(obj: ThrowingConverted): String                                  = obj.value
      def decode(value: String): ThrowingConverted                                = new ThrowingConverted(value)
      override def decodeEither(value: String): Either[String, ThrowingConverted] = throw new IllegalStateException("decodeEither threw")
    }
  }

  final case class Span(start: Int, end: Int) { require(start <= end, "start after end") }
  final case class HasSpan(span: Span, codes: List[Code])
}
