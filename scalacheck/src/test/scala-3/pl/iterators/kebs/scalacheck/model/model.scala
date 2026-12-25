package pl.iterators.kebs.scalacheck

import pl.iterators.kebs.opaque.Opaque
import pl.iterators.kebs.testkit.enums.{Greeting, LongGreeting}

package object model {
  opaque type WrappedInt = Int
  object WrappedInt extends Opaque[WrappedInt, Int] {
    override def apply(value: Int) = value
  }

  case class BasicSample(
      someNumber: Int,
      someText: String,
      wrappedNumber: WrappedInt,
      opaqueInt: WrappedInt,
      greeting: Greeting,
      longGreeting: LongGreeting
  )
}
