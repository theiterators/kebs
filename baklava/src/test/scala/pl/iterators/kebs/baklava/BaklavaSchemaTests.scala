package pl.iterators.kebs.baklava

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.baklava.{Schema, SchemaType}
import pl.iterators.kebs.baklava.schema.KebsBaklavaSchema
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.instances.time.{DurationString, InstantString, LocalDateString, YearMonthString, ZonedDateTimeString}
import pl.iterators.kebs.instances.util.UUIDString
import pl.iterators.kebs.testkit.validation._

import java.net.URI
import java.time.{Duration, Instant, LocalDate, YearMonth, ZonedDateTime}
import java.util.UUID

object BaklavaSchemaTests {
  case class Tags(value: Map[String, Int])
  case class Nickname(value: Option[String])
}

class BaklavaSchemaTests
    extends AnyFunSuite
    with Matchers
    with KebsBaklavaSchema
    with CaseClass1ToValueClass
    with InstantString
    with LocalDateString
    with ZonedDateTimeString
    with YearMonthString
    with DurationString
    with URIString
    with UUIDString {
  import BaklavaFixtures._
  import BaklavaSchemaTests._

  test("value class schema follows the underlying type") {
    val userName = implicitly[Schema[UserName]]
    userName.className shouldBe classOf[UserName].getName
    userName.`type` shouldBe SchemaType.StringType
    userName.format shouldBe None
    userName.`enum` shouldBe None
    userName.required shouldBe true

    val age = implicitly[Schema[Age]]
    age.`type` shouldBe SchemaType.IntegerType
    age.format shouldBe Some("int32")
  }

  test("value class schema keeps the underlying default and description") {
    val base   = Schema.stringSchema.withDefault("joe").withDescription("a user name")
    val schema = valueClassLikeSchema[UserName, String](implicitly, base, implicitly)
    schema.default shouldBe Some(UserName("joe"))
    schema.description shouldBe Some("a user name")
  }

  test("value class schema keeps the underlying map value schema") {
    val schema = implicitly[Schema[Tags]]
    schema.`type` shouldBe SchemaType.ObjectType
    schema.additionalProperties shouldBe true
    schema.additionalPropertiesSchema.map(_.`type`) shouldBe Some(SchemaType.IntegerType)
  }

  test("instance converter schema follows the encoded type, with well-known formats") {
    implicitly[Schema[LocalDate]].format shouldBe Some("date")
    implicitly[Schema[Instant]].format shouldBe Some("date-time")
    implicitly[Schema[ZonedDateTime]].format shouldBe Some("date-time")
    implicitly[Schema[URI]].format shouldBe Some("uri")
    implicitly[Schema[UUID]].format shouldBe Some("uuid")

    val yearMonth = implicitly[Schema[YearMonth]]
    yearMonth.className shouldBe classOf[YearMonth].getName
    yearMonth.`type` shouldBe SchemaType.StringType
    yearMonth.format shouldBe None
    implicitly[Schema[Duration]].format shouldBe None
  }

  test("instance converter schema keeps the encoded default and description") {
    val base   = Schema.stringSchema.withDefault("2024-05").withDescription("a month")
    val schema = instanceConverterSchema[YearMonth, String](implicitly, base, implicitly)
    schema.default shouldBe Some(YearMonth.of(2024, 5))
    schema.description shouldBe Some("a month")
  }

  test("an underlying default that the type rejects is left out") {
    valueClassLikeSchema[Positive, Int](implicitly, Schema.intSchema.withDefault(0), implicitly).default shouldBe None
    valueClassLikeSchema[Code, String](implicitly, Schema.stringSchema.withDefault("abcd"), implicitly).default shouldBe None
    instanceConverterSchema[YearMonth, String](implicitly, Schema.stringSchema.withDefault("May"), implicitly).default shouldBe None
  }

  test("an underlying default whose from or decodeEither throws is left out") {
    valueClassLikeSchema[Throwing, String](implicitly, Schema.stringSchema.withDefault("x"), implicitly).default shouldBe None
    instanceConverterSchema[ThrowingConverted, String](implicitly, Schema.stringSchema.withDefault("x"), implicitly).default shouldBe None
  }

  test("an optional value class or converted type is nullable") {
    implicitly[Schema[Option[UserName]]].nullable shouldBe true
    implicitly[Schema[Option[LocalDate]]].nullable shouldBe true
  }

  test("a value class of an Option is nullable, one of a plain type is not") {
    val nickname = implicitly[Schema[Nickname]]
    nickname.required shouldBe false
    nickname.nullable shouldBe true
    implicitly[Schema[UserName]].nullable shouldBe false
    implicitly[Schema[Option[Nickname]]].nullable shouldBe true
  }

  test("a type converted to an Option is nullable, one converted to a plain type is not") {
    implicit val converter: InstanceConverter[BigInt, Option[String]] =
      InstanceConverter[BigInt, Option[String]](i => Some(i.toString), _.fold(BigInt(0))(BigInt(_)))
    implicitly[Schema[BigInt]].nullable shouldBe true
    implicitly[Schema[LocalDate]].nullable shouldBe false
  }
}
