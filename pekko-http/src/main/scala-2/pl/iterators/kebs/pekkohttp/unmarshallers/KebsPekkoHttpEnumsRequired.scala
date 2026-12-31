package pl.iterators.kebs.pekkohttp.unmarshallers

import org.apache.pekko.http.scaladsl.unmarshalling.FromStringUnmarshaller
import pl.iterators.kebs.core.enums.{EnumLike, IsValueEnum}

import scala.annotation.compileTimeOnly

private[pekkohttp] trait KebsPekkoHttpValueEnumsRequired {
  @compileTimeOnly(
    "No FromStringUnmarshaller of this value enum in scope: mix in KebsPekkoHttpValueEnumUnmarshallers to read it by its value, which has to be a String, Int, Long, Short or Byte, or import from an object that does, or define or import an implicit FromStringUnmarshaller of it. One in the companion of the enum has to be imported"
  )
  implicit def kebsValueEnumUnmarshallerRequired[E: IsValueEnum]: FromStringUnmarshaller[E] = ???
}

// An enum without an unmarshaller would be read by whatever else fits: pekko-http makes one of a String from one of bytes,
// which a JSON support supplies. So it is taken here, and does not compile. The traits for enums extend this one, which
// puts their unmarshallers first; it comes before the one of value enums, so an entry with a name and a value is an enum here.
private[pekkohttp] trait KebsPekkoHttpEnumsRequired extends KebsPekkoHttpValueEnumsRequired {
  @compileTimeOnly(
    "No FromStringUnmarshaller of this enum in scope: mix in KebsPekkoHttpEnumUnmarshallers to read it by its name, or KebsPekkoHttpValueEnumUnmarshallers if it is a value enum, or import from an object that does, or define or import an implicit FromStringUnmarshaller of it. One in the companion of the enum has to be imported"
  )
  implicit def kebsEnumUnmarshallerRequired[E: EnumLike]: FromStringUnmarshaller[E] = ???
}
