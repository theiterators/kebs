package pl.iterators.kebs.scalacheck

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.scalacheck.model._

class AnyValGeneratorsTests extends AnyFunSuite with Matchers {

  test("a case class with an AnyVal case class and enumeratum enums is generated") {
    import KebsArbitrarySupport._

    noException should be thrownBy generate[BasicSample]()
  }
}
