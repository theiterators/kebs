package pl.iterators.kebs.baklava

import pl.iterators.baklava.{BaklavaHeaders, BaklavaPathParams, BaklavaQueryParams}

object BaklavaFixtures {
  object Primitives extends BaklavaQueryParams with BaklavaPathParams with BaklavaHeaders

  case class UserName(value: String)
  case class Age(value: Int)
}
