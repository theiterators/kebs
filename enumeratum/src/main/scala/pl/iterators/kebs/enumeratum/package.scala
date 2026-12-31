package pl.iterators.kebs
package enumeratum

@deprecated(
  "kebs 3 finds enums without this import. While it is in scope, only the enums of the support traits in scope are found: see \"Enums are found without a support trait\" in the migration guide before you take it out. The ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsEnumeratum with KebsValueEnumeratum
