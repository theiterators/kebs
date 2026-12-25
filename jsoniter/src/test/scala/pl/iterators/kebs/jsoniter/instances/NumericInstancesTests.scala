package pl.iterators.kebs.jsoniter.instances

import com.github.plokhotnyuk.jsoniter_scala.core._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.time.LocalDateString
import pl.iterators.kebs.instances.time.mixins.{DurationNanosLong, InstantEpochMilliLong}
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.testkit.samples._

import java.time.Instant

object NumericInstancesTestDomain {
  object Composed extends KebsJsoniter with InstantEpochMilliLong with DurationNanosLong with LocalDateString
  object Defined  extends KebsJsoniter with TimeInstances {
    implicit val instantAsMillis: InstanceConverter[Instant, Long] =
      InstanceConverter[Instant, Long](_.toEpochMilli, Instant.ofEpochMilli)
  }
}

class NumericInstancesTests extends AnyFunSuite with Matchers {
  import NumericInstancesTestDomain._

  test("numeric traits next to the String traits of other types") {
    import Composed._
    val json = meetingInNumbers
    writeToString(meeting) shouldBe json
    readFromString[Meeting](json) shouldBe meeting
  }

  test("a converter defined in the protocol wins over the one of TimeInstances") {
    import Defined._
    val json = meetingWithMillisStart
    writeToString(meeting) shouldBe json
    readFromString[Meeting](json) shouldBe meeting
  }
}
