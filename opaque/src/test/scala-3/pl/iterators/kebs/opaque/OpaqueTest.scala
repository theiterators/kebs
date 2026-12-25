import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.opaque.Opaque
import pl.iterators.kebs.core.valueclasses.ValueClassLike

object OpaqueTestDomain {
  opaque type TestWrappedInt = Int
  object TestWrappedInt extends Opaque[TestWrappedInt, Int]

  opaque type ValidatedTestWrappedString = String
  object ValidatedTestWrappedString extends Opaque[ValidatedTestWrappedString, String] {
    override def validate(value: String): Either[String, ValidatedTestWrappedString] =
      if (value.isEmpty) Left("Empty string") else Right(value.trim)
  }

  extension (s: ValidatedTestWrappedString) {
    def myMap(f: Char => Char): ValidatedTestWrappedString = s.map(f)
  }
}

object OpaqueTestTypeclass {
  trait Showable[A] {
    def show(a: A): String
  }

  given Showable[Int]                                                                  = (a: Int) => a.toString
  given [S, A](using showable: Showable[S], vcLike: ValueClassLike[A, S]): Showable[A] = (a: A) => showable.show(vcLike.unapply(a))
}

class OpaqueTest extends AnyFunSuite with Matchers {
  import OpaqueTestDomain._
  test("equals by the underlying value, and is not its type outside the defining scope") {
    TestWrappedInt(42) shouldEqual TestWrappedInt(42)
    TestWrappedInt(42) shouldNot equal(TestWrappedInt(1337))
    """val s: ValidatedTestWrappedString = ValidatedTestWrappedString("foo")""" should compile
    """val s: String = ValidatedTestWrappedString("foo")""" shouldNot compile
    """implicitly[ValidatedTestWrappedString =:= String]""" shouldNot compile
  }

  test("unwrap gives the underlying value, and from wraps it") {
    TestWrappedInt(42).unwrap shouldEqual 42
    TestWrappedInt.from(42) should equal(Right(TestWrappedInt(42)))
  }

  test("apply and from validate and sanitize, unsafe does neither") {
    an[IllegalArgumentException] should be thrownBy ValidatedTestWrappedString("")
    ValidatedTestWrappedString.unsafe("").unwrap should equal("")
    ValidatedTestWrappedString(" foo ").unwrap should equal("foo")
    ValidatedTestWrappedString.from("") should equal(Left("Empty string"))
    ValidatedTestWrappedString.from(" foo ") should equal(Right(ValidatedTestWrappedString("foo")))
  }

  test("ValueClassLike reads through validate") {
    val vcLike = summon[ValueClassLike[ValidatedTestWrappedString, String]]
    vcLike.from("") should equal(Left("Empty string"))
    vcLike.from(" foo ").map(_.unwrap) should equal(Right("foo"))
  }

  test("extension methods of the defining scope are available outside it") {
    ValidatedTestWrappedString("foo").myMap(_.toUpper) shouldEqual ValidatedTestWrappedString("FOO")
  }

  test("the companion gives a ValueClassLike that validates") {
    "implicitly[ValueClassLike[ValidatedTestWrappedString, String]]" should compile
    implicitly[ValueClassLike[ValidatedTestWrappedString, String]].apply("foo") shouldEqual ValidatedTestWrappedString("foo")
    implicitly[ValueClassLike[ValidatedTestWrappedString, String]].unapply(ValidatedTestWrappedString("foo")) shouldEqual "foo"
    an[IllegalArgumentException] should be thrownBy implicitly[ValueClassLike[ValidatedTestWrappedString, String]].apply("")
  }

  test("a type class instance is derived through ValueClassLike") {
    import OpaqueTestTypeclass._
    "implicitly[Showable[TestWrappedInt]]" should compile
    implicitly[Showable[TestWrappedInt]].show(TestWrappedInt(42)) shouldEqual "42"
  }
}
