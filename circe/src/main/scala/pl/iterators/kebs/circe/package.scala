package pl.iterators.kebs
package circe

@deprecated("extend KebsCirce in an object of your own and import that: the ready-made objects are removed in kebs 4", "3.0.0")
object `package` extends KebsCirce {
  @deprecated(
    "extend KebsCirce in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.snakeCase) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object snakified extends KebsCirceSnakified
  @deprecated(
    "extend KebsCirce in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.capitalized) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object capitalized extends KebsCirceCapitalized
  @deprecated("extend KebsCirceSemiauto in an object of your own and import that: the ready-made objects are removed in kebs 4", "3.0.0")
  object semiauto extends KebsCirceSemiauto
}
