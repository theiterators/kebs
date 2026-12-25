package pl.iterators.kebs.enumeratum

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{ValueEnumLike, ValueEnumLikeEntry}

// the shape of every integration module's value enum codec: V is only known through ValueEnumLike
trait ValueCodec[A] { def describe: String }
object ValueCodec   {
  implicit val intCodec: ValueCodec[Int]       = new ValueCodec[Int] { def describe = "int" }
  implicit val shortCodec: ValueCodec[Short]   = new ValueCodec[Short] { def describe = "short" }
  implicit val stringCodec: ValueCodec[String] = new ValueCodec[String] { def describe = "string" }
  implicit def valueEnumCodec[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E], c: ValueCodec[V]): ValueCodec[E] =
    new ValueCodec[E] { def describe = s"${c.describe}: ${ev.values.mkString(",")}" }
}

class ValueEnumeratumInferenceTests extends AnyFunSuite with Matchers with KebsValueEnumeratum {
  import EnumeratumCompanionTestDomain._

  test("value enum resolves when the value type is inferred") {
    implicitly[ValueCodec[PartialLevel]].describe shouldBe "int: Low,High"
    implicitly[ValueCodec[ShortLevel]].describe shouldBe "short: One,Two"
    implicitly[ValueCodec[Code]].describe shouldBe "string: Ok,Err"
  }
}
