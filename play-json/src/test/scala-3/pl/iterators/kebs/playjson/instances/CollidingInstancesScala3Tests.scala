package pl.iterators.kebs.playjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.time.mixins.InstantEpochMilliLong
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.samples.Meeting
import play.api.libs.json.{Reads, Writes}

import java.time.{Instant, LocalDate}

class CollidingInstancesScala3Tests extends AnyFunSuite with Matchers {

  test("a numeric trait next to TimeInstances is an error") {
    object Colliding extends KebsPlayJson with TimeInstances with InstantEpochMilliLong
    import Colliding.*
    "implicitly[Writes[LocalDate]]" should compile
    "implicitly[Writes[Instant]]" shouldNot typeCheck
    "implicitly[Reads[Instant]]" shouldNot typeCheck
    "implicitly[Writes[Meeting]]" shouldNot typeCheck
  }
}
