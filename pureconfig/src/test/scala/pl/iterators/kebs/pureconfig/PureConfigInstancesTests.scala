package pl.iterators.kebs.pureconfig

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.instances.time.mixins.InstantEpochMilliLong
import pl.iterators.kebs.instances.{NetInstances, TimeInstances, UtilInstances}
import pl.iterators.kebs.testkit.validation._
import pureconfig.error.{ConvertFailure, UserValidationFailed}
import pureconfig.generic.semiauto._
import pureconfig.{ConfigReader, ConfigSource, ConfigWriter}

import java.time.{Instant, YearMonth}
import java.util.{Currency, UUID}

object PureConfigInstancesTestDomain {
  final case class Price(currency: Currency, since: YearMonth, amount: Positive)
}

class PureConfigInstancesTests extends AnyFunSuite with Matchers {
  import PureConfigInstancesTestDomain._

  object Protocol extends KebsPureConfig with TimeInstances with UtilInstances with NetInstances with CaseClass1ToValueClass
  object Milli    extends KebsPureConfig with InstantEpochMilliLong

  private def read[T: ConfigReader](value: String)    = ConfigSource.string(s"key = $value").at("key").load[T]
  private def written[T: ConfigWriter](value: T): Any = ConfigWriter[T].to(value).unwrapped

  test("types with an InstanceConverter") {
    import Protocol._
    read[Currency]("USD") shouldBe Right(Currency.getInstance("USD"))
    written(Currency.getInstance("USD")) shouldBe "USD"
    read[Currency]("nope").isLeft shouldBe true
    read[YearMonth]("\"2026-01\"") shouldBe Right(YearMonth.of(2026, 1))
  }

  test("types that pureconfig reads too") {
    val id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
    val at = Instant.parse("2026-01-02T03:04:05Z")

    {
      import Protocol._
      read[UUID](s""""$id"""") shouldBe Right(id)
      written(id) shouldBe id.toString
      read[Instant](s""""$at"""") shouldBe Right(at)
    }

    {
      import Milli._
      read[Instant](at.toEpochMilli.toString) shouldBe Right(at)
      written(at) shouldBe at.toEpochMilli
    }
  }

  test("as fields") {
    import Protocol._
    implicit val reader: ConfigReader[Price] = deriveReader[Price]
    implicit val writer: ConfigWriter[Price] = deriveWriter[Price]
    val price                                = Price(Currency.getInstance("EUR"), YearMonth.of(2026, 1), Positive(3))
    read[Price]("{ currency = EUR, since = \"2026-01\", amount = 3 }") shouldBe Right(price)
    ConfigWriter[Price].to(price) shouldBe ConfigSource.string("currency = EUR, since = \"2026-01\", amount = 3").value().toOption.get
  }

  test("a value that a value class rejects is a failure, not an exception") {
    import Protocol._
    read[Positive]("0").left.toOption.get.prettyPrint() should include("not positive")
  }

  test("a from or a decodeEither that throws is a failure, not an exception") {
    def reason[T](result: ConfigReader.Result[T]) =
      result.left.toOption.map(_.head).collect { case ConvertFailure(reason, _, _) => reason }
    import Protocol._
    reason(read[Broken]("x")) shouldBe Some(UserValidationFailed("broken from"))
    reason(read[BrokenConverted]("x")) shouldBe Some(UserValidationFailed("broken decodeEither"))
  }

  test("a value class's own from decides, also next to CaseClass1ToValueClass") {
    import Protocol._
    read[Code]("abc") shouldBe Right(Code("abc"))
    read[Code]("abcd").left.toOption.get.prettyPrint() should include("not three letters")
  }
}
