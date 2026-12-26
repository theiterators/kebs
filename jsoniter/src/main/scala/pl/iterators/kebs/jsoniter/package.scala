package pl.iterators.kebs
package jsoniter

@deprecated("extend KebsJsoniter in an object of your own and import that: the ready-made objects are removed in kebs 4", "3.0.0")
object `package` extends KebsJsoniter {
  @deprecated(
    "extend KebsJsoniter in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.snakeCase) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object snakified extends KebsJsoniterSnakified
  @deprecated(
    "extend KebsJsoniter in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.capitalized) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object capitalized extends KebsJsoniterCapitalized
  @deprecated(
    "extend KebsJsoniterSemiauto in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object semiauto extends KebsJsoniterSemiauto
}
