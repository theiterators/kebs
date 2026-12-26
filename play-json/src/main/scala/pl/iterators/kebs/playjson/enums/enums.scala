package pl.iterators.kebs.playjson
package enums

@deprecated(
  "extend KebsPlayJsonEnums with KebsPlayJsonValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsPlayJsonEnums with KebsPlayJsonValueEnums {
  @deprecated(
    "extend KebsPlayJsonEnums with KebsPlayJsonValueEnums in an object of your own, override kebsEnumNaming with EnumNaming.uppercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsPlayJsonEnumsUppercase with KebsPlayJsonValueEnums
  @deprecated(
    "extend KebsPlayJsonEnums with KebsPlayJsonValueEnums in an object of your own, override kebsEnumNaming with EnumNaming.lowercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsPlayJsonEnumsLowercase with KebsPlayJsonValueEnums
}
