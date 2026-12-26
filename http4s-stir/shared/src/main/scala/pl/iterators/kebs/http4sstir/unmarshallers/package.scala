package pl.iterators.kebs.http4sstir
package unmarshallers

@deprecated(
  "extend KebsHttp4sStirUnmarshallers, and KebsHttp4sStirEnumUnmarshallers and KebsHttp4sStirValueEnumUnmarshallers for enums, in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnumUnmarshallers with KebsHttp4sStirValueEnumUnmarshallers
