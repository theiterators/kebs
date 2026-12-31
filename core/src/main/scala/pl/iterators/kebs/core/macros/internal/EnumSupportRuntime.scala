package pl.iterators.kebs.core.macros.internal

// called by generated code, so its binary API is kept across 3.x
object EnumSupportRuntime {
  // enumeratum's Scala 3 findValues finds nothing for an enum declared inside a class
  def nonEmptyOr[E](fromCompanion: List[E], cases: => List[E]): List[E] = if (fromCompanion.nonEmpty) fromCompanion else cases
}
