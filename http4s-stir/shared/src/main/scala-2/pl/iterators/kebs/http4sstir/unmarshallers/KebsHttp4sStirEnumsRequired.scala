package pl.iterators.kebs.http4sstir.unmarshallers

import pl.iterators.stir.unmarshalling.FromStringUnmarshaller
import pl.iterators.kebs.core.enums.{EnumLike, IsValueEnum}

import scala.annotation.compileTimeOnly

private[http4sstir] trait KebsHttp4sStirValueEnumsRequired {
  @compileTimeOnly(
    "No FromStringUnmarshaller of this value enum in scope: mix in KebsHttp4sStirValueEnumUnmarshallers to read it by its value, which has to be a String, Int, Long, Short or Byte, or import from an object that does, or define or import an implicit FromStringUnmarshaller of it. One in the companion of the enum has to be imported"
  )
  implicit def kebsValueEnumUnmarshallerRequired[E: IsValueEnum]: FromStringUnmarshaller[E] = ???
}

// An enum without an unmarshaller would be read by whatever else fits: another instance in scope, or a fallback of the
// library. So it is taken here, and does not compile. The traits for enums extend this one, which
// puts their unmarshallers first; it comes before the one of value enums, so an entry with a name and a value is an enum here.
private[http4sstir] trait KebsHttp4sStirEnumsRequired extends KebsHttp4sStirValueEnumsRequired {
  @compileTimeOnly(
    "No FromStringUnmarshaller of this enum in scope: mix in KebsHttp4sStirEnumUnmarshallers to read it by its name, or KebsHttp4sStirValueEnumUnmarshallers if it is a value enum, or import from an object that does, or define or import an implicit FromStringUnmarshaller of it. One in the companion of the enum has to be imported"
  )
  implicit def kebsEnumUnmarshallerRequired[E: EnumLike]: FromStringUnmarshaller[E] = ???
}
