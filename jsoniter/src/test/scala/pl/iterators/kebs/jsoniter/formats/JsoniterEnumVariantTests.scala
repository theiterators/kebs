package pl.iterators.kebs.jsoniter.formats

import com.github.plokhotnyuk.jsoniter_scala.core._
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.jsoniter.enums.{KebsJsoniterEnumsLowercase, KebsJsoniterEnumsUppercase, KebsJsoniterValueEnums}
import pl.iterators.kebs.testkit.model._

class JsoniterEnumVariantTests extends JsoniterTestBase {
  object Enums extends KebsEnumeratum with KebsValueEnumeratum
  object Uppercase
      extends KebsJsoniter
      with KebsEnumeratum
      with KebsValueEnumeratum
      with KebsJsoniterEnumsUppercase
      with KebsJsoniterValueEnums
  object Lowercase
      extends KebsJsoniter
      with KebsEnumeratum
      with KebsValueEnumeratum
      with KebsJsoniterEnumsLowercase
      with KebsJsoniterValueEnums
  object Renaming extends KebsEnumeratum with KebsJsoniterEnumsUppercase {
    override def namedEnumCodec[E](`enum`: EnumLike[E], naming: EnumNaming): JsonValueCodec[E] =
      super.namedEnumCodec(`enum`, EnumNaming.screamingSnakeCase)
  }

  private val paint = Paint(Color.DarkBlue, Level.High)

  test("a variant mixed into a protocol") {
    locally {
      import Uppercase._
      roundTrip(paint, """{"color":"DARKBLUE","level":2}""")
    }
    locally {
      import Lowercase._
      roundTrip(paint, """{"color":"darkblue","level":2}""")
    }
  }

  test("a variant imported from its package") {
    import Enums._
    locally {
      import pl.iterators.kebs.jsoniter.enums.uppercase._
      roundTrip[Color](Color.DarkBlue, "\"DARKBLUE\"")
      roundTrip[Level](Level.High, "2")
    }
    locally {
      import pl.iterators.kebs.jsoniter.enums.lowercase._
      roundTrip[Color](Color.DarkBlue, "\"darkblue\"")
      roundTrip[Level](Level.High, "2")
    }
  }

  test("a variant uses the methods of the protocol it is mixed into") {
    import Renaming._
    roundTrip[Color](Color.DarkBlue, "\"DARK_BLUE\"")
  }
}
