package pl.iterators.kebs
package sprayjson

@deprecated(
  "extend KebsSprayJson with DefaultJsonProtocol in an object of your own and import that, or KebsSprayJsonSemiauto to have nothing derived implicitly: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsSprayJson with _root_.spray.json.DefaultJsonProtocol {
  @deprecated(
    "extend KebsSprayJson with DefaultJsonProtocol in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.snakeCase) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object snakified extends KebsSprayJsonSnakified with _root_.spray.json.DefaultJsonProtocol
  @deprecated(
    "extend KebsSprayJson with DefaultJsonProtocol in an object of your own, override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.capitalized) and import that: the ready-made objects are removed in kebs 4",
    "3.0.0"
  )
  object capitalized extends KebsSprayJsonCapitalized with _root_.spray.json.DefaultJsonProtocol

  @deprecated("Use pl.iterators.kebs.sprayjson.enums.KebsSprayJsonEnums", "3.0.0")
  type KebsSprayJsonEnums = enums.KebsSprayJsonEnums
  @deprecated("Use pl.iterators.kebs.sprayjson.enums.KebsSprayJsonValueEnums", "3.0.0")
  type KebsSprayJsonValueEnums = enums.KebsSprayJsonValueEnums
}
