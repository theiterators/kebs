package pl.iterators.kebs
package enumeratum

@deprecated(
  "extend KebsEnumeratum with KebsValueEnumeratum in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsEnumeratum with KebsValueEnumeratum
