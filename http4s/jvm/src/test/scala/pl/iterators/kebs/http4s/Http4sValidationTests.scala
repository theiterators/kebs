package pl.iterators.kebs.http4s

import cats.effect.IO
import cats.effect.unsafe.IORuntime
import org.http4s._
import org.http4s.dsl.io._
import org.http4s.implicits._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.macros.ValueClassLike

import java.util.UUID

object Http4sValidationTestDomain {
  final case class Code(value: String)
  object Code {
    implicit val valueClassLike: ValueClassLike[Code, String] =
      new ValueClassLike[Code, String](Code(_), _.value, s => if (s.length == 3) Right(Code(s)) else Left("not three letters"))
  }

  final class Ticks(val value: Int)
  object Ticks {
    implicit val converter: InstanceConverter[Ticks, Int] = new InstanceConverter[Ticks, Int] {
      def encode(ticks: Ticks): Int = ticks.value
      def decode(value: Int): Ticks = if (value < 0) throw new IllegalArgumentException("negative ticks") else new Ticks(value)
    }
  }

  final class Broken(val value: String)
  object Broken {
    implicit val valueClassLike: ValueClassLike[Broken, String] =
      new ValueClassLike[Broken, String](new Broken(_), _.value, _ => throw new IllegalStateException("broken from"))
  }

  final class BrokenConverted(val value: Long)
  object BrokenConverted {
    implicit val converter: InstanceConverter[BrokenConverted, Long] = new InstanceConverter[BrokenConverted, Long] {
      def encode(broken: BrokenConverted): Long                               = broken.value
      def decode(value: Long): BrokenConverted                                = new BrokenConverted(value)
      override def decodeEither(value: Long): Either[String, BrokenConverted] = throw new IllegalStateException("broken decodeEither")
    }
  }

  final case class Account(id: UUID)
  object Account {
    implicit val valueClassLike: ValueClassLike[Account, UUID] = new ValueClassLike[Account, UUID](Account(_), _.id)
  }
}

class Http4sValidationTests extends AnyFunSuite with Matchers {
  import Http4sValidationTestDomain._

  implicit private val runtime: IORuntime = IORuntime.global

  private object CodeParam            extends QueryParamDecoderMatcher[Code]("code")
  private object BrokenParam          extends QueryParamDecoderMatcher[Broken]("from")
  private object BrokenConvertedParam extends QueryParamDecoderMatcher[BrokenConverted]("decode")
  private val CodeVar   = WrappedString[Code]
  private val TicksVar  = InstanceInt[Ticks]
  private val BrokenVar = WrappedString[Broken]

  private val routes = HttpRoutes.of[IO] {
    case GET -> Root / "path" / CodeVar(code)                   => Ok(code.value)
    case GET -> Root / "path" / other                           => Ok(s"other $other")
    case GET -> Root / "ticks" / TicksVar(ticks)                => Ok(ticks.value.toString)
    case GET -> Root / "broken" / BrokenVar(broken)             => Ok(broken.value)
    case GET -> Root / "query" :? CodeParam(code)               => Ok(code.value)
    case GET -> Root / "broken" :? BrokenParam(broken)          => Ok(broken.value)
    case GET -> Root / "broken" :? BrokenConvertedParam(broken) => Ok(broken.value.toString)
  }

  private def run(uri: Uri): (Status, String) = {
    val response = routes.orNotFound.run(Request[IO](Method.GET, uri)).unsafeRunSync()
    (response.status, response.as[String].unsafeRunSync())
  }

  test("a value class's own from decides in paths") {
    run(uri"/path/abc") shouldBe ((Status.Ok, "abc"))
    run(uri"/path/abcd") shouldBe ((Status.Ok, "other abcd"))
  }

  test("a value class's own from decides in queries") {
    run(uri"/query?code=abc") shouldBe ((Status.Ok, "abc"))
    QueryParamDecoder[Code].decode(QueryParameterValue("abcd")).toEither.left.map(_.head.sanitized) shouldBe Left("not three letters")
  }

  test("a path segment that a converter rejects does not match") {
    run(uri"/ticks/1") shouldBe ((Status.Ok, "1"))
    run(uri"/ticks/-1") shouldBe ((Status.NotFound, "Not found"))
    run(uri"/ticks/x") shouldBe ((Status.NotFound, "Not found"))
  }

  test("a path segment whose from or decodeEither throws does not match") {
    run(uri"/broken/x") shouldBe ((Status.NotFound, "Not found"))
    InstanceLong[BrokenConverted].unapply("1") shouldBe None
  }

  test("a query parameter whose from or decodeEither throws is a ParseFailure") {
    def failure[T: QueryParamDecoder](value: String) = QueryParamDecoder[T].decode(QueryParameterValue(value)).swap.toOption.map(_.head)
    failure[Broken]("x") shouldBe Some(ParseFailure("broken from", "broken from"))
    failure[BrokenConverted]("1") shouldBe Some(ParseFailure("broken decodeEither", "broken decodeEither"))
    run(uri"/broken?from=x") shouldBe ((Status.NotFound, "Not found"))
    run(uri"/broken?decode=1") shouldBe ((Status.NotFound, "Not found"))
  }

  test("a path segment that is not of the wrapped type does not match") {
    val id = "8cc82b40-71bc-4e50-ac7e-8227013f37ea"
    WrappedUUID[Account].unapply(id) shouldBe Some(Account(UUID.fromString(id)))
    List("", "x", "8cc82b40").foreach(WrappedUUID[Account].unapply(_) shouldBe None)
    List("", "x", "1.0", "99999999999").foreach(InstanceInt[Ticks].unapply(_) shouldBe None)
  }
}
