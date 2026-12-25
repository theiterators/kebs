package pl.iterators.kebs.testkit

import pl.iterators.kebs.core.enums.ValueEnumLikeEntry

// of enumeratum on Scala 2, enum on Scala 3
object enums {
  enum Greeting {
    case Hello, GoodBye, Hi, Bye
  }

  enum LongGreeting(val value: Long) extends ValueEnumLikeEntry[Long] {
    case Hello   extends LongGreeting(0L)
    case GoodBye extends LongGreeting(1L)
    case Hi      extends LongGreeting(2L)
    case Bye     extends LongGreeting(3L)
  }

  enum LibraryItem(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Book     extends LibraryItem(1)
    case Movie    extends LibraryItem(2)
    case Magazine extends LibraryItem(3)
    case CD       extends LibraryItem(4)
  }

  enum ShirtSize(val value: String) extends ValueEnumLikeEntry[String] {
    case Small  extends ShirtSize("S")
    case Medium extends ShirtSize("M")
    case Large  extends ShirtSize("L")
  }

  enum SortOrder {
    case Asc
    case Desc
  }
}
