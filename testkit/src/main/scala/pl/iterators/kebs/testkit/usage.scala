package pl.iterators.kebs.testkit

object usage {
  final case class Hidden private (a: Int, b: Int = 3)
  object Hidden { def apply(a: Int, b: Int): Hidden = new Hidden(a, b.max(0)) }
  // neither the constructor nor the apply of these can be called outside of them
  final case class Closed private (a: Int, b: Int)
  object Closed { private def apply(a: Int, b: Int): Closed = new Closed(a, b) }
  final case class Token private (value: String)
  object Token {
    private def apply(value: String): Token = new Token(value)
    def of(value: String): Token            = new Token(value)
  }
  final case class Session(token: Token, n: Int)

  sealed trait Special
  case object `my-case`                     extends Special
  final case class `other+case`(`f-f`: Int) extends Special

  sealed trait Typed
  final case class Named(`type`: String) extends Typed
}
