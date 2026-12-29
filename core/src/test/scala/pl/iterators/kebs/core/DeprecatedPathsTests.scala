package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

object DeprecatedPathsDomain {
  final case class Id(value: Int)
  final case class Written(value: Long)
  object Written {
    @nowarn("cat=deprecation")
    implicit val rep: macros.ValueClassLike[Written, Long] = new macros.ValueClassLike[Written, Long](Written(_), _.value)
  }

  @nowarn("cat=deprecation")
  object Protocol extends macros.CaseClass1ToValueClass
}

// kebs 2 had these two in core.macros
@nowarn("cat=deprecation")
class DeprecatedPathsTests extends AnyFunSuite with Matchers {
  import DeprecatedPathsDomain._

  test("CaseClass1ToValueClass from core.macros, mixed in and imported") {
    import Protocol._
    implicitly[macros.ValueClassLike[Id, Int]].apply(1) shouldBe Id(1)
    locally {
      import pl.iterators.kebs.core.macros.CaseClass1ToValueClass._
      implicitly[valueclasses.ValueClassLike[Id, Int]].unapply(Id(2)) shouldBe 2
    }
  }

  test("a hand-written ValueClassLike through core.macros") {
    implicitly[valueclasses.ValueClassLike[Written, Long]].from(3L) shouldBe Right(Written(3L))
  }

  test("an import of the old path still compiles") {
    "{ import pl.iterators.kebs.core.macros.ValueClassLike; implicitly[ValueClassLike[Written, Long]] }" should compile
  }
}
