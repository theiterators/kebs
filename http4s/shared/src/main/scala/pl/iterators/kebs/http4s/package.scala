package pl.iterators.kebs
package http4s

@deprecated(
  "extend KebsHttp4s, and KebsHttp4sEnums and KebsHttp4sValueEnums for enums, in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsHttp4s with enums.KebsHttp4sEnums with enums.KebsHttp4sValueEnums
