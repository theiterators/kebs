package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}

// Scala 2 may not know the cases of a sealed type yet where the type is declared further down
class EnumUsedAboveItsDefinitionTests extends AnyFunSuite with Matchers {
  test("an enum is found above its definition") {
    implicitly[EnumLike[LaterDefined]].names shouldBe List("one", "two")
    implicitly[EnumLike[LaterDefinedInObject.Nested]].names shouldBe List("three")
    implicitly[ValueEnumLike[Int, LaterDefinedValue]].values shouldBe List(LaterDefinedValue.Four)
  }
}

sealed abstract class LaterDefined(val entryName: String)
object LaterDefined {
  case object One extends LaterDefined("one")
  case object Two extends LaterDefined("two")
  val values: List[LaterDefined] = List(One, Two)
}

object LaterDefinedInObject {
  sealed trait Nested { def entryName: String }
  object Nested       {
    val values: List[Nested] = List(Three)
    case object Three extends Nested { def entryName: String = "three" }
  }
}

sealed abstract class LaterDefinedValue(val value: Int) extends ValueEnumLikeEntry[Int]
object LaterDefinedValue {
  case object Four extends LaterDefinedValue(4)
}
