package pl.iterators.kebs.circe.instances

import io.circe.parser.decode
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.time.LocalDateString
import pl.iterators.kebs.instances.time.mixins.{DurationNanosLong, InstantEpochMilliLong}
import pl.iterators.kebs.testkit.samples._

import java.time.Instant

object NumericInstancesTestDomain {
  object Composed extends KebsCirce with InstantEpochMilliLong with DurationNanosLong with LocalDateString
  object Defined  extends KebsCirce with TimeInstances {
    implicit val instantAsMillis: InstanceConverter[Instant, Long] =
      InstanceConverter[Instant, Long](_.toEpochMilli, Instant.ofEpochMilli)
  }
}

class NumericInstancesTests extends AnyFunSuite with Matchers {
  import NumericInstancesTestDomain._

  test("numeric traits next to the String traits of other types") {
    import Composed._
    val json = meetingInNumbers
    meeting.asJson.noSpaces shouldBe json
    decode[Meeting](json) shouldBe Right(meeting)
  }

  test("a converter defined in the protocol wins over the one of TimeInstances") {
    import Defined._
    val json = meetingWithMillisStart
    meeting.asJson.noSpaces shouldBe json
    decode[Meeting](json) shouldBe Right(meeting)
  }
}
