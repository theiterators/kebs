package pl.iterators.kebs.playjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.time.LocalDateString
import pl.iterators.kebs.instances.time.mixins.{DurationNanosLong, InstantEpochMilliLong}
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.samples._
import play.api.libs.json.Json

import java.time.Instant

object NumericInstancesTestDomain {
  object Composed extends KebsPlayJson with InstantEpochMilliLong with DurationNanosLong with LocalDateString
  object Defined  extends KebsPlayJson with TimeInstances {
    implicit val instantAsMillis: InstanceConverter[Instant, Long] =
      InstanceConverter[Instant, Long](_.toEpochMilli, Instant.ofEpochMilli)
  }
}

class NumericInstancesTests extends AnyFunSuite with Matchers {
  import NumericInstancesTestDomain._

  test("numeric traits next to the String traits of other types") {
    import Composed._
    val json = Json.parse(meetingInNumbers)
    Json.toJson(meeting) shouldBe json
    json.as[Meeting] shouldBe meeting
  }

  test("a converter defined in the protocol wins over the one of TimeInstances") {
    import Defined._
    val json = Json.parse(meetingWithMillisStart)
    Json.toJson(meeting) shouldBe json
    json.as[Meeting] shouldBe meeting
  }
}
