package pl.iterators.kebs.sprayjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.time.LocalDateString
import pl.iterators.kebs.instances.time.mixins.{DurationNanosLong, InstantEpochMilliLong}
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.samples._
import spray.json._

import java.time.{Instant, LocalDate}

object NumericInstancesTestDomain {
  object Composed extends DefaultJsonProtocol with KebsSprayJson with InstantEpochMilliLong with DurationNanosLong with LocalDateString
  object Defined  extends DefaultJsonProtocol with KebsSprayJson with TimeInstances {
    implicit val instantAsMillis: InstanceConverter[Instant, Long] =
      InstanceConverter[Instant, Long](_.toEpochMilli, Instant.ofEpochMilli)
  }
  object Colliding extends DefaultJsonProtocol with KebsSprayJson with TimeInstances with InstantEpochMilliLong
}

class NumericInstancesTests extends AnyFunSuite with Matchers {
  import NumericInstancesTestDomain._

  test("numeric traits next to the String traits of other types") {
    import Composed._
    val json = meetingInNumbers.parseJson
    meeting.toJson shouldBe json
    json.convertTo[Meeting] shouldBe meeting
  }

  test("a converter defined in the protocol wins over the one of TimeInstances") {
    import Defined._
    val json = meetingWithMillisStart.parseJson
    meeting.toJson shouldBe json
    json.convertTo[Meeting] shouldBe meeting
  }

  test("a numeric trait next to TimeInstances is an error") {
    import Colliding._
    "implicitly[JsonFormat[LocalDate]]" should compile
    "implicitly[JsonFormat[Instant]]" shouldNot typeCheck
    "implicitly[JsonFormat[Meeting]]" shouldNot typeCheck
  }
}
