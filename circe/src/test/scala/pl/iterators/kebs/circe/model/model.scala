package pl.iterators.kebs.circe

import java.time.ZonedDateTime

package object model {

  case class E(noFormat: ZonedDateTime)

  case class DTO1(c: C, i: Int)
  case class DTO2(c: Option[C], i: Int)

  case class Parametrized1[T](field: T)
  case class Parametrized2[T0, T1](field1: T0, field2: T1)

  case class C(anInteger: Int)
  case class D(intField: Int, stringField: String)
  case object F

  case class Compound(CField: C, DField: D)

  case class R(a: Int, rs: Seq[R])
}
