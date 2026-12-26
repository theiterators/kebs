package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.model.{Rank, Size}
import pl.iterators.kebs.doobie.{H2, KebsDoobie}
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieValueEnums}

class DoobieEnumTraitsTests extends AnyFunSuite with Matchers {
  object Names extends KebsDoobie with KebsDoobieEnums
  object Both  extends KebsDoobie with KebsDoobieEnums with KebsDoobieValueEnums

  test("an entry with a name and a value is written by its value where both enum traits are mixed in") {
    import Both._
    H2.stored[Size](Size.Small) shouldBe "s"
    H2.read[Size]("'s'") shouldBe Size.Small
    H2.stored[Rank](Rank.Second, "int") shouldBe "2"
    H2.read[Rank]("2", "int") shouldBe Rank.Second
  }

  test("an entry with a name and a value is written by its name with the trait for enums only") {
    import Names._
    H2.stored[Size](Size.Small) shouldBe "Small"
    H2.read[Rank]("'Second'") shouldBe Rank.Second
  }
}
