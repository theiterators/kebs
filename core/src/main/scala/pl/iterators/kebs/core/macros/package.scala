package pl.iterators.kebs.core

// where these three lived in kebs 2 and in the 3.0 snapshots
package object macros {
  @deprecated("use pl.iterators.kebs.core.valueclasses.ValueClassLike", "3.0.0")
  type ValueClassLike[VC, F1] = valueclasses.ValueClassLike[VC, F1]
  @deprecated("use pl.iterators.kebs.core.valueclasses.ValueClassLike", "3.0.0")
  val ValueClassLike: valueclasses.ValueClassLike.type = valueclasses.ValueClassLike

  @deprecated("use pl.iterators.kebs.core.valueclasses.ValueClass", "3.0.0")
  type ValueClass[VC] = valueclasses.ValueClass[VC]
  @deprecated("use pl.iterators.kebs.core.valueclasses.ValueClass", "3.0.0")
  val ValueClass: valueclasses.ValueClass.type = valueclasses.ValueClass

  @deprecated("use pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass", "3.0.0")
  type CaseClass1ToValueClass = valueclasses.CaseClass1ToValueClass
  @deprecated("use pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass", "3.0.0")
  val CaseClass1ToValueClass: valueclasses.CaseClass1ToValueClass.type = valueclasses.CaseClass1ToValueClass
}
