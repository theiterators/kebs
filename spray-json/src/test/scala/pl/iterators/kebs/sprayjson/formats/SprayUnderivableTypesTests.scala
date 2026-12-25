package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.compileErrors
import spray.json._

object SprayUnderivableTypesTestDomain {
  object Protocol extends DefaultJsonProtocol with KebsSprayJson
  import Protocol._

  trait Open
  sealed trait NoCases

  sealed trait Known
  object Known {
    final case class One(n: Int) extends Known
    implicit val format: JsonFormat[Known] = deriveFormat[Known]
  }

  final case class Item(n: Int, s: String)
  object Item {
    implicit val format: JsonFormat[Item] = deriveFormat[Item]
  }
  final case class Page[T](items: List[T])
  object Page {
    implicit def format[T](implicit items: RootJsonFormat[T]): RootJsonFormat[Page[T]] = deriveFormat[Page[T]]
  }
  final case class HasPage(page: Page[Item], n: Int)
}

class SprayUnderivableTypesTests extends AnyFunSuite with Matchers {
  import SprayUnderivableTypesTestDomain._
  import Protocol._

  private val domain                                         = "pl.iterators.kebs.sprayjson.formats.SprayUnderivableTypesTestDomain"
  private def cannotDerive(tpe: String, why: String): String =
    s"Kebs cannot derive spray.json.JsonFormat[$tpe]: $tpe $why. " +
      s"Use the instance in scope, if there is one, or define an implicit spray.json.JsonFormat[$tpe]"

  test("a derive method says why it does not derive a type") {
    compileErrors("deriveFormat[Open]") shouldBe List(cannotDerive(s"$domain.Open", "is not a case class or a sealed hierarchy"))
    compileErrors("deriveFormat[NoCases]") shouldBe List(cannotDerive(s"$domain.NoCases", "has no cases"))
    compileErrors("deriveFormat[Option[Int]]") shouldBe List(
      cannotDerive("scala.Option[scala.Int]", "belongs to the standard library")
    )
    compileErrors("deriveFormat[org.apache.pekko.Done]") shouldBe List(cannotDerive("org.apache.pekko.Done", "belongs to pekko"))
  }

  test("an instance that asks for a more specific type class than there is") {
    compileErrors("deriveFormat[HasPage]") shouldBe List(
      s"There is a spray.json.JsonFormat[$domain.Page[$domain.Item]], but what it needs is in scope only as JsonFormat, " +
        "not as the more specific type class that it asks for. Let it ask for JsonFormat"
    )
  }

  test("an implicit entry point says why it steps aside") {
    compileErrors("Protocol.kebsAutoJsonFormatSealed[Option[Int]]").mkString should include(
      "belongs to the standard library, pekko or akka, and kebs leaves their types to other instances: define or import one"
    )
    compileErrors("Protocol.kebsAutoJsonFormatSealed[Known]").mkString should include(
      "Known has an instance already, and kebs leaves it to that one. The derive methods of the protocol derive another"
    )
  }
}
