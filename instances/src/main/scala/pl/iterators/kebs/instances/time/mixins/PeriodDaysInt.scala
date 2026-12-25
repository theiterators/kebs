package pl.iterators.kebs.instances.time.mixins

import pl.iterators.kebs.core.instances.InstanceConverter
import java.time.Period

trait PeriodDaysInt {
  implicit val periodDaysFormatter: InstanceConverter[Period, Int] =
    InstanceConverter.apply[Period, Int](_.getDays, Period.ofDays)
}
