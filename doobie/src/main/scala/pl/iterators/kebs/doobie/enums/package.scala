package pl.iterators.kebs.doobie
package enums

@deprecated(
  "extend KebsDoobieEnums with KebsDoobieValueEnums in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsDoobieEnums with KebsDoobieValueEnums {
  @deprecated(
    "extend KebsDoobieEnums with KebsDoobieValueEnums in an object of your own, override kebsEnumNaming with EnumNaming.uppercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsDoobieEnumsUppercase with KebsDoobieValueEnums

  @deprecated(
    "extend KebsDoobieEnums with KebsDoobieValueEnums in an object of your own, override kebsEnumNaming with EnumNaming.lowercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsDoobieEnumsLowercase with KebsDoobieValueEnums
}
