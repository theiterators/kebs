package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.baklava.{BaklavaQueryParams, Schema, ToQueryParam}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

object BaklavaPackagesTestDomain {
  case class Login(value: String)
}

class BaklavaPackagesTests extends AnyFunSuite with Matchers with BaklavaQueryParams with CaseClass1ToValueClass {
  import BaklavaPackagesTestDomain._

  test("the params package gives what KebsBaklavaParams gives") {
    import pl.iterators.kebs.baklava.params._
    implicitly[ToQueryParam[Login]].apply(Login("joe")) shouldBe Seq("joe")
  }

  test("the schema package gives what KebsBaklavaSchema gives") {
    import pl.iterators.kebs.baklava.schema._
    implicitly[Schema[Login]].className shouldBe classOf[Login].getName
  }
}
