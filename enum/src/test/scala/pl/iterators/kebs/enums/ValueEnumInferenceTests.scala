package pl.iterators.kebs.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{ValueEnumLike, ValueEnumLikeEntry}

// the shape of every integration module's value enum codec: V is only known through ValueEnumLike
trait ValueCodec[A] { def describe: String }
object ValueCodec   {
  implicit val intCodec: ValueCodec[Int]            = new ValueCodec[Int] { def describe = "int" }
  implicit val stringCodec: ValueCodec[String]      = new ValueCodec[String] { def describe = "string" }
  implicit val decimalCodec: ValueCodec[BigDecimal] = new ValueCodec[BigDecimal] { def describe = "decimal" }
  implicit def valueEnumCodec[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E], c: ValueCodec[V]): ValueCodec[E] =
    new ValueCodec[E] { def describe = s"${c.describe}: ${ev.values.mkString(",")}" }
}

object ValueEnumInferenceTestDomain {
  sealed abstract class Size(val value: Int) extends ValueEnumLikeEntry[Int]
  case object S                              extends Size(1)
  case object L                              extends Size(3)

  sealed abstract class Code(val value: String) extends ValueEnumLikeEntry[String]
  case object Ok                                extends Code("ok")
  case object Err                               extends Code("err")

  sealed abstract class Rate(val value: BigDecimal) extends ValueEnumLikeEntry[BigDecimal]
  case object Reduced                               extends Rate(BigDecimal("0.08"))
  case object Standard                              extends Rate(BigDecimal("0.23"))
}

class ValueEnumInferenceTests extends AnyFunSuite with Matchers with KebsValueEnum {
  import ValueEnumInferenceTestDomain._

  test("value enum resolves when the value type is inferred") {
    implicitly[ValueCodec[Size]].describe shouldBe "int: S,L"
    implicitly[ValueCodec[Code]].describe shouldBe "string: Ok,Err"
  }

  test("the value type can be any type") {
    implicitly[ValueCodec[Rate]].describe shouldBe "decimal: Reduced,Standard"
    implicitly[ValueEnumLike[BigDecimal, Rate]].withValue(BigDecimal("0.23")) shouldBe Standard
  }
}
