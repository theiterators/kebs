package pl.iterators.kebs
package http4s

@deprecated(
  "extend KebsHttp4s, and KebsHttp4sEnumQueryParamDecoders and KebsHttp4sValueEnumQueryParamDecoders for enums, in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsHttp4s with KebsHttp4sEnumQueryParamDecoders with KebsHttp4sValueEnumQueryParamDecoders
