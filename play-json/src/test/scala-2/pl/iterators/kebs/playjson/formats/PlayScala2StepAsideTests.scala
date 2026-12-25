package pl.iterators.kebs.playjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.compileErrors

object PlayScala2StepAsideTestDomain {
  object Protocol extends KebsPlayJson

  case object Only
}

class PlayScala2StepAsideTests extends AnyFunSuite with Matchers {
  import PlayScala2StepAsideTestDomain._

  test("a case object is not derived implicitly at its own type") {
    compileErrors("Protocol.kebsAutoWrites[Only.type]").mkString should endWith(
      "Only.type is an object, which is derived implicitly only as a case of a sealed hierarchy"
    )
  }
}
