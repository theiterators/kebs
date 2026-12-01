package pl.iterators.kebs.scalacheck

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import java.net.URL

// Scala.js and Native have no java.net.URL
class JvmGeneratorsTests extends AnyFunSuite with Matchers {
  import KebsArbitrarySupport._

  test("URL") {
    noException should be thrownBy generate[URL]()
  }
}
