package pl.iterators.kebs.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}

object DeclarationOrderTestDomain {
  object Weekday extends Enumeration {
    val Monday, Tuesday, Wednesday, Thursday, Friday, Saturday = Value
  }

  sealed abstract class Step(val value: Int) extends ValueEnumLikeEntry[Int]
  case object Zeta                           extends Step(60)
  case object Alpha                          extends Step(10)
  case object Mid                            extends Step(30)
  case object Beta                           extends Step(20)
  case object Omega                          extends Step(50)
  case object Gamma                          extends Step(40)
}

// more than four entries: a Map of up to four keeps the order by itself
class DeclarationOrderTests extends AnyFunSuite with Matchers with KebsEnum with KebsValueEnum {
  import DeclarationOrderTestDomain._

  test("a scala.Enumeration keeps its order through fromOrdinal and indexOf") {
    val weekdays = implicitly[EnumLike[Weekday.Value]]
    import Weekday._
    val declared = List(Monday, Tuesday, Wednesday, Thursday, Friday, Saturday)
    weekdays.values shouldBe declared
    weekdays.names shouldBe List("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    declared.indices.map(weekdays.fromOrdinal) shouldBe declared
    declared.map(weekdays.indexOf) shouldBe declared.indices
  }

  test("a value enum of case objects keeps the declaration order, not that of the values, through fromOrdinal and indexOf") {
    val steps    = implicitly[ValueEnumLike[Int, Step]]
    val declared = List(Zeta, Alpha, Mid, Beta, Omega, Gamma)
    steps.values shouldBe declared
    declared.indices.map(steps.fromOrdinal) shouldBe declared
    declared.map(steps.indexOf) shouldBe declared.indices
  }

  test("an ordinal that no entry has is a NoSuchElementException") {
    a[NoSuchElementException] should be thrownBy implicitly[EnumLike[Weekday.Value]].fromOrdinal(6)
    a[NoSuchElementException] should be thrownBy implicitly[ValueEnumLike[Int, Step]].fromOrdinal(-1)
  }
}
