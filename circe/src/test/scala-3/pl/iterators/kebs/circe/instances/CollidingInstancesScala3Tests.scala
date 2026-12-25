package pl.iterators.kebs.circe.instances

import io.circe.{Decoder, Encoder}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.time.mixins.InstantEpochMilliLong
import pl.iterators.kebs.testkit.samples.Meeting

import java.time.{Instant, LocalDate}

class CollidingInstancesScala3Tests extends AnyFunSuite with Matchers {

  test("a numeric trait next to TimeInstances is an error") {
    object Colliding extends KebsCirce with TimeInstances with InstantEpochMilliLong
    import Colliding.*
    "implicitly[Encoder[LocalDate]]" should compile
    "implicitly[Encoder[Instant]]" shouldNot typeCheck
    "implicitly[Decoder[Instant]]" shouldNot typeCheck
    "implicitly[Encoder[Meeting]]" shouldNot typeCheck
  }
}
