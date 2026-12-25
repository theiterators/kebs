package pl.iterators.kebs.enums

import org.scalacheck.Prop.forAll
import org.scalacheck.{Gen, Properties}

import pl.iterators.kebs.core.enums.{ValueEnumLike, ValueEnumLikeEntry}

object ValueEnumTest extends Properties("ValueEnumLike of a Scala 3 enum") with KebsValueEnum {

  enum ColorButRGB(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Red   extends ColorButRGB(0xff0000)
    case Green extends ColorButRGB(0x00ff00)
    case Blue  extends ColorButRGB(0x0000ff)
  }

  property("has every case and finds it by value and ordinal") = forAll(Gen.oneOf(ColorButRGB.values.toList)) { (color: ColorButRGB) =>
    val tc = implicitly[ValueEnumLike[Int, ColorButRGB]]
    tc.values.contains(color) && tc.valueOf(color.value) == color && tc.fromOrdinal(color.ordinal) == color
  }
}
