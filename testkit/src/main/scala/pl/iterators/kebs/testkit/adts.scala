package pl.iterators.kebs.testkit

object adts {
  sealed trait Mark
  final case class Dot(size: Double)    extends Mark
  final case class Line(a: Int, b: Int) extends Mark

  sealed trait Animal
  sealed trait Pet                         extends Animal
  final case class Dog(name: String)       extends Pet
  final case class Wolf(pack: Int, a: Int) extends Animal
  final case class Zoo(animals: List[Animal], favourite: Option[Animal])
}
