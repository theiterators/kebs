package pl.iterators.kebs
package playjson

@deprecated("extend KebsPlayJson in an object of your own and import that: the ready-made objects are removed in kebs 4", "3.0.0")
object `package` extends KebsPlayJson {
  @deprecated(
    "extend KebsPlayJson in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.snakeCase) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object snakified extends KebsPlayJsonSnakified
  @deprecated(
    "extend KebsPlayJson in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.capitalized) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object capitalized extends KebsPlayJsonCapitalized
  @deprecated(
    "extend KebsPlayJsonSemiauto in an object of your own and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object semiauto extends KebsPlayJsonSemiauto
}
