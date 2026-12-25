package pl.iterators.kebs.sprayjson
package enums

@deprecated(
  "extend KebsSprayJsonEnums with KebsSprayJsonValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsSprayJsonEnums with KebsSprayJsonValueEnums {
  @deprecated(
    "extend KebsSprayJsonEnumsUppercase with KebsSprayJsonValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsSprayJsonEnumsUppercase with KebsSprayJsonValueEnums
  @deprecated(
    "extend KebsSprayJsonEnumsLowercase with KebsSprayJsonValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsSprayJsonEnumsLowercase with KebsSprayJsonValueEnums
}
