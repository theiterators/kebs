package pl.iterators.kebs.jsoniter
package enums

@deprecated(
  "extend KebsJsoniterEnums with KebsJsoniterValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsJsoniterEnums with KebsJsoniterValueEnums {
  @deprecated(
    "extend KebsJsoniterEnums with KebsJsoniterValueEnums in an object of your own, override kebsEnumNaming with EnumNaming.uppercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsJsoniterEnumsUppercase with KebsJsoniterValueEnums
  @deprecated(
    "extend KebsJsoniterEnums with KebsJsoniterValueEnums in an object of your own, override kebsEnumNaming with EnumNaming.lowercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsJsoniterEnumsLowercase with KebsJsoniterValueEnums
}
