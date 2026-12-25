package pl.iterators.kebs.enums

import scala.collection.immutable
import org.scalacheck.Prop.forAll
import org.scalacheck.{Gen, Properties}
import pl.iterators.kebs.core.enums.EnumLike
import pl.iterators.kebs.enums.domain.ColorDomain

object EnumTest extends Properties("EnumLike of a scala.Enumeration") with KebsEnum {

  property("has every value and finds it by name") = forAll(Gen.oneOf(ColorDomain.colorValues)) { (color: ColorDomain.ColorType) =>
    val tc = implicitly[EnumLike[ColorDomain.ColorType]]
    tc.values.contains(color) && tc.valueOf(color.toString) == color
  }
}
