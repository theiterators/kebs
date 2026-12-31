package pl.iterators.kebs.pekkohttp
package unmarshallers

@deprecated(
  "extend KebsPekkoHttpUnmarshallers, and KebsPekkoHttpEnums and KebsPekkoHttpValueEnums for enums, in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object `package` extends KebsPekkoHttpUnmarshallers with enums.KebsPekkoHttpEnums with enums.KebsPekkoHttpValueEnums
