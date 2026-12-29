package pl.iterators.kebs.core

// where these two lived in kebs 2
package object macros {
  @deprecated("use pl.iterators.kebs.core.valueclasses.ValueClassLike", "3.0.0")
  type ValueClassLike[VC, F1] = valueclasses.ValueClassLike[VC, F1]
  @deprecated("use pl.iterators.kebs.core.valueclasses.ValueClassLike", "3.0.0")
  val ValueClassLike: valueclasses.ValueClassLike.type = valueclasses.ValueClassLike

  @deprecated("use pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass", "3.0.0")
  type CaseClass1ToValueClass = valueclasses.CaseClass1ToValueClass
  @deprecated("use pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass", "3.0.0")
  val CaseClass1ToValueClass: valueclasses.CaseClass1ToValueClass.type = valueclasses.CaseClass1ToValueClass
}
