package pl.iterators.kebs.jsoniter.formats

import com.github.plokhotnyuk.jsoniter_scala.core._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.model.{Rank, Size}
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.jsoniter.enums.{KebsJsoniterEnums, KebsJsoniterValueEnums}

class JsoniterEnumTraitsTests extends AnyFunSuite with Matchers {
  object Names extends KebsJsoniter with KebsJsoniterEnums
  object Both  extends KebsJsoniter with KebsJsoniterEnums with KebsJsoniterValueEnums

  test("an entry with a name and a value is written by its value where both enum traits are mixed in") {
    import Both._
    writeToString[Size](Size.Small) shouldBe "\"s\""
    readFromString[Size]("\"s\"") shouldBe Size.Small
    writeToString[Rank](Rank.Second) shouldBe "2"
    readFromString[Rank]("2") shouldBe Rank.Second
  }

  test("an entry with a name and a value is written by its name with the trait for enums only") {
    import Names._
    writeToString[Size](Size.Small) shouldBe "\"Small\""
    readFromString[Rank]("\"Second\"") shouldBe Rank.Second
  }
}
