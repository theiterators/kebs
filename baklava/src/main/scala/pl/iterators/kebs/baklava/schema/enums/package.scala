package pl.iterators.kebs.baklava.schema
package enums

@deprecated(
  "extend KebsBaklavaEnumsSchema with KebsBaklavaValueEnumsSchema in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsBaklavaEnumsSchema with KebsBaklavaValueEnumsSchema {
  @deprecated(
    "extend KebsBaklavaEnumsSchema with KebsBaklavaValueEnumsSchema in an object of your own, override kebsEnumNaming with EnumNaming.uppercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsBaklavaEnumsUppercaseSchema with KebsBaklavaValueEnumsSchema
  @deprecated(
    "extend KebsBaklavaEnumsSchema with KebsBaklavaValueEnumsSchema in an object of your own, override kebsEnumNaming with EnumNaming.lowercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsBaklavaEnumsLowercaseSchema with KebsBaklavaValueEnumsSchema
}
