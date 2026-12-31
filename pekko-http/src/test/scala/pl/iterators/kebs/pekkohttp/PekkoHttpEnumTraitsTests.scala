package pl.iterators.kebs.pekkohttp

import org.apache.pekko.http.scaladsl.testkit.ScalatestRouteTest
import org.apache.pekko.http.scaladsl.unmarshalling.FromStringUnmarshaller
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.pekkohttp.unmarshallers.KebsPekkoHttpUnmarshallers
import pl.iterators.kebs.pekkohttp.enums.{KebsPekkoHttpEnums, KebsPekkoHttpValueEnums}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Rank, Size}

import scala.util.Try

// what each trait leaves out is in PekkoHttpEnumRequiredTests
class PekkoHttpEnumTraitsTests extends AnyFunSuite with Matchers with ScalatestRouteTest with ScalaFutures {
  object Names  extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnums
  object Values extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpValueEnums
  object Both   extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnums with KebsPekkoHttpValueEnums

  private def unmarshalled[A](raw: String)(implicit unmarshaller: FromStringUnmarshaller[A]): Option[A] =
    Try(unmarshaller(raw).futureValue).toOption

  test("KebsPekkoHttpEnums adds those of enums") {
    import Names._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
  }

  test("KebsPekkoHttpValueEnums adds those of value enums") {
    import Values._
    unmarshalled[Level]("2") shouldBe Some(Level.High)
    unmarshalled[Grade]("b") shouldBe Some(Grade.B)
  }

  test("entries with a name and a value are read by value where both traits are mixed in") {
    import Both._
    unmarshalled[Size]("s") shouldBe Some(Size.Small)
    unmarshalled[Size]("Small") shouldBe None
    unmarshalled[Rank]("2") shouldBe Some(Rank.Second)
    unmarshalled[Rank]("Second") shouldBe None
  }

  test("entries with a name and a value are read by name with KebsPekkoHttpEnums only") {
    import Names._
    unmarshalled[Size]("Small") shouldBe Some(Size.Small)
    unmarshalled[Rank]("second") shouldBe Some(Rank.Second)
  }

  test("KebsPekkoHttp is the unmarshallers and the matchers") {
    object Http extends KebsPekkoHttp with KebsPekkoHttpEnums
    import Http._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    org.apache.pekko.http.scaladsl.server.PathMatchers.Segment.asEnum[Color] should not be null
  }

  test("the traits for enums have the names of kebs 2 too") {
    object Kebs2
        extends KebsPekkoHttpUnmarshallers
        with unmarshallers.KebsPekkoHttpEnumUnmarshallers
        with unmarshallers.KebsPekkoHttpValueEnumUnmarshallers
    import Kebs2._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    unmarshalled[Level]("2") shouldBe Some(Level.High)
  }
}
