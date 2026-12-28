package pl.iterators.kebs.circe.formats

import io.circe.{Decoder, Encoder}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.{KebsCirceEnums, KebsCirceValueEnums}
import pl.iterators.kebs.core.enums.ValueEnumLikeEntry
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Level}

object CirceEnumSupportTraitsTests {
  // a value enum that is not of Enumeratum
  sealed abstract class Tier(val value: Int) extends ValueEnumLikeEntry[Int]
  object Tier {
    case object Free extends Tier(0)
    case object Paid extends Tier(1)
  }
  final case class Plan(color: Color, level: Level, tier: Tier)
}

// JSON that kebs 2 code writes must not change because kebs 3 finds more enums
class CirceEnumSupportTraitsTests extends AnyFunSuite with Matchers {
  import CirceEnumSupportTraitsTests._

  object WithSupportTraits extends KebsCirce with KebsCirceEnums with KebsCirceValueEnums with KebsEnumeratum with KebsValueEnumeratum
  object Without           extends KebsCirce with KebsCirceEnums with KebsCirceValueEnums

  private val plan = Plan(Color.Red, Level.High, Tier.Paid)

  test("with the support traits of Enumeratum in the protocol, a value enum of another kind is no enum for it") {
    import WithSupportTraits._
    val json = Encoder[Plan].apply(plan)
    json.noSpaces shouldBe """{"color":"Red","level":2,"tier":{"Paid":{}}}"""
    Decoder[Plan].decodeJson(json) shouldBe Right(plan)
  }

  test("without a support trait in the protocol, every kind is found") {
    import Without._
    val json = Encoder[Plan].apply(plan)
    json.noSpaces shouldBe """{"color":"Red","level":2,"tier":1}"""
    Decoder[Plan].decodeJson(json) shouldBe Right(plan)
  }
}
