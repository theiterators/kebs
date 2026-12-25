package pl.iterators.kebs.scalacheck

import org.scalacheck.Arbitrary
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.testkit.validation._

class ValidationGeneratorsTests extends AnyFunSuite with Matchers {
  import KebsArbitrarySupport._
  import CaseClass1ToValueClass._

  private def samples[T](n: Int)(implicit arbitrary: Arbitrary[T]): List[T] = List.fill(n)(arbitrary.arbitrary.sample).flatten

  test("values that a value class rejects are not generated") {
    val values = samples[Positive](500)
    values should not be empty
    all(values.map(_.value)) should be > 0
  }

  test("a value class's own from decides, also next to CaseClass1ToValueClass") {
    all(samples[Code](500).map(_.value.length)) shouldBe 3
  }
}
