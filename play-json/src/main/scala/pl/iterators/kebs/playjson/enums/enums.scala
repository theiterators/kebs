package pl.iterators.kebs.playjson
package enums

@deprecated(
  "extend KebsPlayJsonEnums with KebsPlayJsonValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsPlayJsonEnums with KebsPlayJsonValueEnums {
  @deprecated(
    "extend KebsPlayJsonEnumsUppercase with KebsPlayJsonValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsPlayJsonEnumsUppercase with KebsPlayJsonValueEnums
  @deprecated(
    "extend KebsPlayJsonEnumsLowercase with KebsPlayJsonValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsPlayJsonEnumsLowercase with KebsPlayJsonValueEnums
}
