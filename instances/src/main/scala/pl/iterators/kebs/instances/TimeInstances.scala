package pl.iterators.kebs.instances

import pl.iterators.kebs.instances.time.{
  DayOfWeekInt,
  DurationString,
  InstantString,
  LocalDateString,
  LocalDateTimeString,
  LocalTimeString,
  MonthDayString,
  MonthInt,
  OffsetDateTimeString,
  OffsetTimeString,
  PeriodString,
  YearInt,
  YearMonthString,
  ZoneIdString,
  ZoneOffsetString,
  ZonedDateTimeString
}

trait TimeInstances
    extends InstantString
    with DayOfWeekInt
    with DurationString
    with LocalDateString
    with LocalDateTimeString
    with LocalTimeString
    with MonthDayString
    with MonthInt
    with OffsetDateTimeString
    with OffsetTimeString
    with PeriodString
    with YearMonthString
    with YearInt
    with ZonedDateTimeString
    with ZoneIdString
    with ZoneOffsetString

@deprecated(
  "extend the trait TimeInstances in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object TimeInstances extends TimeInstances
