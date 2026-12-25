package pl.iterators.kebs.testkit

object config {
  final case class WithDefault(a: Int, b: String = "x", c: Option[Int] = Some(3))
  final case class InnerPart(someField: Int)
  final case class OuterPart(innerPart: InnerPart, otherField: String)
  final case class Tag(name: String, x: Int)
  final case class Tagged(tags: List[Tag], first: Option[Tag])
  final case class Page(pageNumber: Int, lastPage: Option[Int])
}
