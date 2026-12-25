package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.{CaseClass1ToValueClass, ValueClassLike}

object ValueClassLikeTestDomain {
  final case class Plain(value: String)
  final case class Box[A](a: A)
  final case class Positive(value: Int)
  object Positive {
    def apply(value: Int): Positive = {
      require(value > 0, "must be positive")
      new Positive(value)
    }
  }
  final case class Email(value: String)
  object Email {
    def apply(value: String): Email = new Email(value.toLowerCase)
  }
  final case class Two(a: Int, b: Int)
  final case class Wrapped(value: String) extends AnyVal
  final case class Validated(value: Int)  extends AnyVal
  object Validated {
    def apply(value: Int): Validated = {
      require(value > 0, "must be positive")
      new Validated(value)
    }
  }
  final class NotCase(val value: Int)
  sealed abstract case class Doubled private (value: Int)
  object Doubled {
    def apply(value: Int): Doubled = {
      require(value % 2 == 0, "odd")
      new Doubled(value) {}
    }
  }
  sealed abstract case class NeverBuilt(value: Int)
  final case class Trimmed(value: String)
  object Trimmed {
    def apply(text: String): Trimmed = new Trimmed(text.trim)
  }
  final case class Numbered[A](value: Int)
  object Numbered {
    def apply[A]: Numbered[A]             = new Numbered[A](-1)
    def apply[A](value: Any): Numbered[A] = new Numbered[A](-2)
  }

  final class Suffix(val text: String)
  final case class Suffixed(value: String)
  object Suffixed {
    def apply(value: String)(implicit suffix: Suffix): Suffixed = new Suffixed(value + suffix.text)
  }
  final case class Even(value: Int)
  object Even {
    def apply(value: Int): Either[String, Even] = if (value % 2 == 0) Right(new Even(value)) else Left("odd")
  }
  final case class Odd private (value: Int)
  object Odd {
    def apply(value: Int): Either[String, Odd] = if (value % 2 != 0) Right(new Odd(value)) else Left("even")
  }
  final case class Ranked(value: Int)
  object Ranked {
    def apply(value: Int): Either[String, Ranked]        = if (value > 0) Right(new Ranked(value)) else Left("not positive")
    implicit val valueClass: ValueClassLike[Ranked, Int] =
      new ValueClassLike[Ranked, Int](new Ranked(_), _.value, value => Ranked(value))
  }
}

class ValueClassLikeTests extends AnyFunSuite with Matchers with CaseClass1ToValueClass {
  import ValueClassLikeTestDomain._

  test("derives apply/unapply for a single-field case class") {
    val rep = implicitly[ValueClassLike[Plain, String]]
    rep.apply("a") shouldBe Plain("a")
    rep.unapply(Plain("b")) shouldBe "b"
  }

  test("infers the field type through an outer implicit") {
    def find[T, A](implicit rep: ValueClassLike[T, A]): ValueClassLike[T, A] = rep
    find[Plain, String].unapply(Plain("c")) shouldBe "c"
  }

  test("generic case class") {
    implicitly[ValueClassLike[Box[Int], Int]].apply(1) shouldBe Box(1)
  }

  test("an apply with an implicit parameter list is not used, also where it could be called") {
    implicit val suffix: Suffix = new Suffix("!")
    implicitly[ValueClassLike[Suffixed, String]].from("a").map(_.value) shouldBe Right("a")
  }

  test("an apply that returns an Either is not used") {
    Even(1) shouldBe Left("odd")
    implicitly[ValueClassLike[Even, Int]].from(1).map(_.value) shouldBe Right(1)
  }

  test("an apply that returns an Either does not make up for a constructor that is not accessible") {
    assertDoesNotCompile("implicitly[ValueClassLike[Odd, Int]]")
  }

  test("an instance in the companion validates with an apply that returns an Either") {
    implicitly[ValueClassLike[Ranked, Int]].from(0) shouldBe Left("not positive")
    implicitly[ValueClassLike[Ranked, Int]].from(1).map(_.value) shouldBe Right(1)
  }

  test("uses the companion apply (validation)") {
    val rep = implicitly[ValueClassLike[Positive, Int]]
    an[IllegalArgumentException] should be thrownBy rep.apply(-1)
  }

  test("uses the companion apply (normalisation)") {
    implicitly[ValueClassLike[Email, String]].apply("A@B.PL").value shouldBe "a@b.pl"
  }

  test("uses a companion apply whose parameter is not named after the field") {
    implicitly[ValueClassLike[Trimmed, String]].apply(" x ").value shouldBe "x"
  }

  test("does not use an apply that takes no field or a wider one") {
    implicitly[ValueClassLike[Numbered[String], Int]].apply(1).value shouldBe 1
  }

  test("no instance for a 2-field case class or a non-case class") {
    assertDoesNotCompile("implicitly[ValueClassLike[Two, Int]]")
    assertDoesNotCompile("implicitly[ValueClassLike[NotCase, Int]]")
  }

  test("AnyVal case class (Scala 3 synthesises no Mirror for it)") {
    val rep = implicitly[ValueClassLike[Wrapped, String]]
    rep.apply("a") shouldBe Wrapped("a")
    rep.unapply(Wrapped("b")) shouldBe "b"
  }

  test("AnyVal case class: field type inferred, companion apply honoured") {
    def find[T, A](implicit rep: ValueClassLike[T, A]): ValueClassLike[T, A] = rep
    find[Wrapped, String].unapply(Wrapped("c")) shouldBe "c"
    an[IllegalArgumentException] should be thrownBy find[Validated, Int].apply(0)
  }

  test("an abstract case class is built through its companion's apply, and is no value class without one") {
    import CaseClass1ToValueClass._
    implicitly[ValueClassLike[Doubled, Int]].from(2) shouldBe Right(Doubled(2))
    implicitly[ValueClassLike[Doubled, Int]].from(1) shouldBe Left("requirement failed: odd")
    "implicitly[ValueClassLike[NeverBuilt, Int]]" shouldNot compile
  }

  test("from turns apply's exception into its message") {
    import CaseClass1ToValueClass._
    implicitly[ValueClassLike[Positive, Int]].from(1) shouldBe Right(Positive(1))
    implicitly[ValueClassLike[Positive, Int]].from(0) shouldBe Left("requirement failed: must be positive")
    new ValueClassLike[Plain, String](_ => throw new IllegalStateException(), _.value).from("x") shouldBe Left(
      "java.lang.IllegalStateException"
    )
  }

  test("a hand-written from is kept") {
    val vcl = new ValueClassLike[Plain, String](Plain(_), _.value, s => if (s.isEmpty) Left("empty") else Right(Plain(s)))
    vcl.from("") shouldBe Left("empty")
    vcl.apply("") shouldBe Plain("")
  }

  test("a hand-written from that throws is a rejection with the exception's message") {
    val vcl = new ValueClassLike[Plain, String](
      Plain(_),
      _.value,
      s => if (s.isEmpty) throw new IllegalStateException("empty") else Right(Plain(s))
    )
    vcl.from("a") shouldBe Right(Plain("a"))
    vcl.from("") shouldBe Left("empty")
    new ValueClassLike[Plain, String](Plain(_), _.value, _ => throw new IllegalStateException()).from("x") shouldBe Left(
      "java.lang.IllegalStateException"
    )
  }

  test("modules read an InstanceConverter so that a decodeEither that throws is a rejection") {
    import pl.iterators.kebs.core.instances.InstanceConverter
    val throwing = new InstanceConverter[Plain, String] {
      def encode(plain: Plain): String                                = plain.value
      def decode(value: String): Plain                                = Plain(value)
      override def decodeEither(value: String): Either[String, Plain] =
        if (value.isEmpty) throw new IllegalStateException("empty") else Right(Plain(value))
    }
    InstanceConverter.reading(throwing)("a") shouldBe Right(Plain("a"))
    InstanceConverter.reading(throwing)("") shouldBe Left("empty")
    InstanceConverter.reading(InstanceConverter[Int, String](_.toString, _.toInt))("1") shouldBe Right(1)
  }

  test("InstanceConverter's decodeEither turns decode's exception into its message") {
    val converter = pl.iterators.kebs.core.instances.InstanceConverter[Int, String](_.toString, _.toInt)
    converter.decodeEither("1") shouldBe Right(1)
    converter.decodeEither("x").left.toOption.get should include("cannot be parsed from x")
  }

  test("the message of an InstanceConverter's error names the format") {
    val converter = pl.iterators.kebs.core.instances.InstanceConverter[Integer, String](_.toString, Integer.valueOf(_), Some("digits"))
    converter.decodeEither("x") shouldBe Left("java.lang.Integer cannot be parsed from x - should be in format digits")
  }
}
