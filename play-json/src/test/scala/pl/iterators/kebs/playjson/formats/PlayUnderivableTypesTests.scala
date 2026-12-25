package pl.iterators.kebs.playjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.compileErrors
import play.api.libs.json._

object PlayUnderivableTypesTestDomain {
  object Protocol extends KebsPlayJson

  trait Open
  sealed trait Tree[A] extends Iterable[A]
}

class PlayUnderivableTypesTests extends AnyFunSuite with Matchers {
  import PlayUnderivableTypesTestDomain._
  import Protocol._

  private val domain = "pl.iterators.kebs.playjson.formats.PlayUnderivableTypesTestDomain"
  private def cannotDerive(typeClass: String, tpe: String, why: String): String =
    s"Kebs cannot derive play.api.libs.json.$typeClass[$tpe]: $tpe $why. " +
      s"Use the instance in scope, if there is one, or define an implicit play.api.libs.json.$typeClass[$tpe]"

  test("a derive method says why it does not derive a type") {
    val notDerived = "is not a case class or a sealed hierarchy"
    compileErrors("deriveReads[Open]") shouldBe List(cannotDerive("Reads", s"$domain.Open", notDerived))
    compileErrors("deriveWrites[Open]") shouldBe List(cannotDerive("Writes", s"$domain.Open", notDerived))
    compileErrors("deriveFormat[Open]") shouldBe List(cannotDerive("Reads", s"$domain.Open", notDerived))
  }

  test("a collection is not written as an object") {
    val list = "scala.collection.immutable.List[scala.Int]"
    val tree = s"$domain.Tree[scala.Int]"
    compileErrors("deriveWrites[List[Int]]") shouldBe List(cannotDerive("Writes", list, "belongs to the standard library"))
    compileErrors("deriveFormat[List[Int]]") shouldBe List(cannotDerive("Reads", list, "belongs to the standard library"))
    compileErrors("deriveWrites[Tree[Int]]") shouldBe List(
      cannotDerive("Writes", tree, "is a collection, which is not written as an object")
    )
  }
}
