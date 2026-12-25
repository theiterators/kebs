package pl.iterators.kebs.testkit

// companion applies whose parameters are not named after the fields, or not in their order
object applies {
  final case class Interval(from: Int, to: Int)
  object Interval {
    def apply(lo: Int, hi: Int): Interval = {
      require(lo <= hi, "from after to")
      new Interval(lo, hi)
    }
  }
  final case class HasInterval(interval: Interval, name: String)

  final case class Login private (user: String, tries: Int)
  object Login {
    def apply(name: String, count: Int = 0): Login = new Login(name.toLowerCase, count)
  }

  final case class Trimmed(value: String)
  object Trimmed {
    def apply(text: String): Trimmed = new Trimmed(text.trim)
  }

  final case class Distinct[A](left: A, right: A)
  object Distinct {
    def apply[X](one: X, two: X): Distinct[X] = {
      require(one != two, "twice the same")
      new Distinct(one, two)
    }
  }

  // named after the fields, in another order
  final case class Segment(start: Int, end: Int)
  object Segment {
    def apply(end: Int, start: Int): Segment = {
      require(start <= end, "start after end")
      new Segment(start, end)
    }
  }

  // one parameter is named after the other field
  final case class Slot(from: Int, to: Int)
  object Slot {
    def apply(to: Int, start: Int): Slot = {
      require(start <= to, "from after to")
      new Slot(start, to)
    }
  }

  // named after a field of another type
  final case class Label(id: Int, text: String)
  object Label {
    def apply(text: Int, id: String): Label = new Label(text, id.trim)
  }

  // the apply that takes the fields as they are, whatever the overloads
  final case class Measure(value: Int, unit: String)
  object Measure {
    def apply(unit: String, value: Int): Measure = new Measure(-value, s"reversed $unit")
    def apply(number: Any, of: Any): Measure     = new Measure(0, s"wider $number $of")
    def apply(text: String): Measure             = new Measure(text.length, "characters")
  }
}
