package pl.iterators.kebs.baklava.params
package enums

@deprecated(
  "extend KebsBaklavaEnumsParams with KebsBaklavaValueEnumsParams in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsBaklavaEnumsParams with KebsBaklavaValueEnumsParams {
  @deprecated(
    "extend KebsBaklavaEnumsParams with KebsBaklavaValueEnumsParams in an object of your own, override kebsEnumNaming with EnumNaming.uppercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object uppercase extends KebsBaklavaEnumsUppercaseParams with KebsBaklavaValueEnumsParams
  @deprecated(
    "extend KebsBaklavaEnumsParams with KebsBaklavaValueEnumsParams in an object of your own, override kebsEnumNaming with EnumNaming.lowercase and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object lowercase extends KebsBaklavaEnumsLowercaseParams with KebsBaklavaValueEnumsParams
}
