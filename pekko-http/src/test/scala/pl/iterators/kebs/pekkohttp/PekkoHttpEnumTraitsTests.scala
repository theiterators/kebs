package pl.iterators.kebs.pekkohttp

import org.apache.pekko.http.scaladsl.testkit.ScalatestRouteTest
import org.apache.pekko.http.scaladsl.unmarshalling.FromStringUnmarshaller
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.pekkohttp.unmarshallers.{
  KebsPekkoHttpEnumUnmarshallers,
  KebsPekkoHttpUnmarshallers,
  KebsPekkoHttpValueEnumUnmarshallers
}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Rank, Size}

import scala.util.Try

class PekkoHttpEnumTraitsTests
    extends AnyFunSuite
    with Matchers
    with ScalatestRouteTest
    with ScalaFutures
    with KebsEnumeratum
    with KebsValueEnumeratum {
  object ValueClasses extends KebsPekkoHttpUnmarshallers
  object Names        extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers
  object Values       extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpValueEnumUnmarshallers
  object Both         extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers with KebsPekkoHttpValueEnumUnmarshallers

  private def unmarshalled[A](raw: String)(implicit unmarshaller: FromStringUnmarshaller[A]): Option[A] =
    Try(unmarshaller(raw).futureValue).toOption

  test("KebsPekkoHttpUnmarshallers alone has no unmarshallers of enums") {
    import ValueClasses._
    "implicitly[FromStringUnmarshaller[Color]]" shouldNot typeCheck
    "implicitly[FromStringUnmarshaller[Level]]" shouldNot typeCheck
    "implicitly[FromStringUnmarshaller[Grade]]" shouldNot typeCheck
  }

  test("KebsPekkoHttpEnumUnmarshallers adds those of enums") {
    import Names._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    "implicitly[FromStringUnmarshaller[Level]]" shouldNot typeCheck
  }

  test("KebsPekkoHttpValueEnumUnmarshallers adds those of value enums") {
    import Values._
    unmarshalled[Level]("2") shouldBe Some(Level.High)
    unmarshalled[Grade]("b") shouldBe Some(Grade.B)
    "implicitly[FromStringUnmarshaller[Color]]" shouldNot typeCheck
  }

  test("entries with a name and a value are read by value where both traits are mixed in") {
    import Both._
    unmarshalled[Size]("s") shouldBe Some(Size.Small)
    unmarshalled[Size]("Small") shouldBe None
    unmarshalled[Rank]("2") shouldBe Some(Rank.Second)
    unmarshalled[Rank]("Second") shouldBe None
  }

  test("entries with a name and a value are read by name with KebsPekkoHttpEnumUnmarshallers only") {
    import Names._
    unmarshalled[Size]("Small") shouldBe Some(Size.Small)
    unmarshalled[Rank]("second") shouldBe Some(Rank.Second)
  }
}
