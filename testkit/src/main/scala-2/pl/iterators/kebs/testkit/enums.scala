package pl.iterators.kebs.testkit

import enumeratum.values.{IntEnum, IntEnumEntry, LongEnum, LongEnumEntry, StringEnum, StringEnumEntry}
import enumeratum.{Enum, EnumEntry}
import pl.iterators.kebs.core.enums.ValueEnumLikeEntry

// of enumeratum on Scala 2, enum on Scala 3
object enums {
  sealed trait Greeting extends EnumEntry
  object Greeting       extends Enum[Greeting] {
    case object Hello   extends Greeting
    case object GoodBye extends Greeting
    case object Hi      extends Greeting
    case object Bye     extends Greeting

    val values = findValues
  }

  sealed abstract class LongGreeting(val value: Long) extends LongEnumEntry with ValueEnumLikeEntry[Long]
  object LongGreeting                                 extends LongEnum[LongGreeting] {
    case object Hello   extends LongGreeting(0L)
    case object GoodBye extends LongGreeting(1L)
    case object Hi      extends LongGreeting(2L)
    case object Bye     extends LongGreeting(3L)

    val values = findValues
  }

  sealed abstract class LibraryItem(val value: Int) extends IntEnumEntry with ValueEnumLikeEntry[Int]
  object LibraryItem                                extends IntEnum[LibraryItem] {
    case object Book     extends LibraryItem(1)
    case object Movie    extends LibraryItem(2)
    case object Magazine extends LibraryItem(3)
    case object CD       extends LibraryItem(4)

    val values = findValues
  }

  sealed abstract class ShirtSize(val value: String) extends StringEnumEntry with ValueEnumLikeEntry[String]
  object ShirtSize                                   extends StringEnum[ShirtSize] {
    case object Small  extends ShirtSize("S")
    case object Medium extends ShirtSize("M")
    case object Large  extends ShirtSize("L")

    val values = findValues
  }

  sealed trait SortOrder extends EnumEntry
  object SortOrder       extends Enum[SortOrder] {
    case object Asc  extends SortOrder
    case object Desc extends SortOrder

    val values = findValues
  }
}
