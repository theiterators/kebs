package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.{ValueClass, ValueClassLike}

object ValueClassDerivesTestDomain {
  final case class Email(value: String) derives ValueClass
  final case class Id(value: Long) extends AnyVal derives ValueClass
  final case class Code private (value: String) derives ValueClass
  object Code {
    def apply(value: String): Code = new Code(value.toUpperCase)
  }
}

class ValueClassDerivesTests extends AnyFunSuite with Matchers {
  import ValueClassDerivesTestDomain.*

  test("derives ValueClass") {
    summon[ValueClassLike[Email, String]].apply("a") shouldBe Email("a")
    summon[ValueClassLike[Id, Long]].unapply(Id(2L)) shouldBe 2L
  }

  test("derives ValueClass on a private constructor builds through the public apply") {
    summon[ValueClassLike[Code, String]].apply("ab").value shouldBe "AB"
  }

  test("derives ValueClass needs exactly one field") {
    "final case class Two(a: Int, b: Int) derives ValueClass" shouldNot compile
  }
}
