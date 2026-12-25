package pl.iterators.kebs.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}

object DeclarationOrderScala3TestDomain {
  enum Planet {
    case Mercury, Venus, Earth, Mars, Jupiter, Saturn
  }

  enum Step(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Zeta  extends Step(60)
    case Alpha extends Step(10)
    case Mid   extends Step(30)
    case Beta  extends Step(20)
    case Omega extends Step(50)
    case Gamma extends Step(40)
  }
}

class DeclarationOrderScala3Tests extends AnyFunSuite with Matchers with KebsEnum with KebsValueEnum {
  import DeclarationOrderScala3TestDomain._

  test("a Scala 3 enum keeps its ordinals through fromOrdinal and indexOf") {
    val planets = implicitly[EnumLike[Planet]]
    planets.values shouldBe Planet.values.toList
    planets.names shouldBe List("Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn")
    Planet.values.map(_.ordinal).map(planets.fromOrdinal) shouldBe Planet.values
    Planet.values.map(planets.indexOf) shouldBe Planet.values.map(_.ordinal)
  }

  test("a Scala 3 value enum keeps its ordinals, not the order of the values, through fromOrdinal and indexOf") {
    val steps = implicitly[ValueEnumLike[Int, Step]]
    steps.values shouldBe Step.values.toList
    Step.values.map(_.ordinal).map(steps.fromOrdinal) shouldBe Step.values
    Step.values.map(steps.indexOf) shouldBe Step.values.map(_.ordinal)
  }
}
