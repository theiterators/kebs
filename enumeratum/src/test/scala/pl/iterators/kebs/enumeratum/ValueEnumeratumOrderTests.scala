package pl.iterators.kebs.enumeratum

import enumeratum.values._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{ValueEnumLike, ValueEnumLikeEntry}

object ValueEnumeratumOrderTestDomain {
  sealed abstract class Distance(val value: Long) extends LongEnumEntry with ValueEnumLikeEntry[Long]
  object Distance                                 extends LongEnum[Distance] {
    case object Marathon extends Distance(42195L)
    case object Sprint   extends Distance(100L)
    case object Mile     extends Distance(1609L)
    case object Lap      extends Distance(400L)
    case object Orbit    extends Distance(40075000000L)
    case object Half     extends Distance(21097L)
    val values = findValues
  }

  sealed abstract class Grade(val value: Char) extends CharEnumEntry with ValueEnumLikeEntry[Char]
  object Grade                                 extends CharEnum[Grade] {
    case object Pass extends Grade('p')
    case object Fail extends Grade('f')
    val values = findValues
  }
}

class ValueEnumeratumOrderTests extends AnyFunSuite with Matchers with KebsValueEnumeratum {
  import ValueEnumeratumOrderTestDomain._

  // more than four entries: a Map of up to four keeps the order by itself
  test("a value enum keeps the declaration order, not that of the values, through fromOrdinal and indexOf") {
    import Distance._
    val distances = implicitly[ValueEnumLike[Long, Distance]]
    val declared  = List(Marathon, Sprint, Mile, Lap, Orbit, Half)
    distances.values shouldBe declared
    declared.indices.map(distances.fromOrdinal) shouldBe declared
    declared.map(distances.indexOf) shouldBe declared.indices
  }

  test("Long and Char value enums find their entries by value") {
    implicitly[ValueEnumLike[Long, Distance]].withValue(40075000000L) shouldBe Distance.Orbit
    implicitly[ValueEnumLike[Char, Grade]].withValue('f') shouldBe Grade.Fail
  }
}
