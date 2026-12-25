package pl.iterators.kebs.testkit

object recursion {
  final case class Thing(id: String, parent: Option[Thing])
  final case class Tree(value: Int, children: List[Tree])
  final case class A(name: String, b: Option[B])
  final case class B(as: List[A], n: Int)
  final case class InnerPair(a: Int, b: String)
  final case class Wrapper(inner: InnerPair)
  final case class HasWrapper(w: Wrapper, n: Int)
  final case class Tree2(value: Int, children: Children2)
  final case class Children2(list: List[Tree2])
  final case class RecE(name: String, next: Either[String, List[RecE]])
}
