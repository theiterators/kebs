package pl.iterators.kebs.jsoniter.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.testkit.compileErrors

object JsoniterUnderivableTypesTestDomain {
  object Protocol extends KebsJsoniter

  trait Open
  case object Only
  final case class ByOpen(counts: Map[Open, Int])
}

class JsoniterUnderivableTypesTests extends AnyFunSuite with Matchers {
  import JsoniterUnderivableTypesTestDomain._
  import Protocol._

  private val library                                        = "com.github.plokhotnyuk.jsoniter_scala.core"
  private val open                                           = "pl.iterators.kebs.jsoniter.formats.JsoniterUnderivableTypesTestDomain.Open"
  private val byOpen                                         = s"scala.collection.immutable.Map[$open, scala.Int]"
  private def cannotDerive(tpe: String, why: String): String =
    s"Kebs cannot derive $library.JsonValueCodec[$tpe]: $why. " +
      s"Use the instance in scope, if there is one, or define an implicit $library.JsonValueCodec[$tpe]"

  test("a derive method says why it does not derive a type") {
    compileErrors("deriveCodec[Open]") shouldBe List(cannotDerive(open, s"$open is not a case class or a sealed hierarchy"))
    compileErrors("deriveCodec[Only.type]").mkString should include(
      "Only.type is an object, which is derived only as a case of a sealed hierarchy"
    )
  }

  test("a map whose keys have no codec") {
    compileErrors("deriveCodec[Map[Open, Int]]") shouldBe List(cannotDerive(byOpen, s"its keys have no $library.JsonKeyCodec[$open]"))
    compileErrors("deriveCodec[ByOpen]").mkString should endWith(
      s"define or import an implicit $library.JsonValueCodec[$byOpen], " +
        s"or what it lacks: $library.JsonKeyCodec[$open] for its keys or $library.JsonValueCodec[scala.Int] for its values"
    )
  }

  test("the implicit entry point says what it is for") {
    compileErrors("Protocol.kebsAutoJsonValueCodec[String]").mkString should (startWith(
      "Kebs offers an implicit JsonValueCodec only of case classes, sealed hierarchies and collections that have none, not of "
    ) and endWith("String: use deriveCodec, or define one"))
  }
}
