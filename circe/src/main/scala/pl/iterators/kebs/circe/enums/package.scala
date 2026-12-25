package pl.iterators.kebs.circe
package enums

@deprecated(
  "extend KebsCirceEnums with KebsCirceValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsCirceEnums with KebsCirceValueEnums {
  @deprecated(
    "extend KebsCirceEnumsUppercase with KebsCirceValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsCirceEnumsUppercase with KebsCirceValueEnums
  @deprecated(
    "extend KebsCirceEnumsLowercase with KebsCirceValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsCirceEnumsLowercase with KebsCirceValueEnums
}
