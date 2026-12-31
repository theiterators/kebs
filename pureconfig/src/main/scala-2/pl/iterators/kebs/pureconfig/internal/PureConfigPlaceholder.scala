package pl.iterators.kebs.pureconfig.internal

import scala.annotation.compileTimeOnly

// what is left of the rejection of an enum where a macro types the code again, and the annotation of a local definition is
// lost, as shapeless does for the fields of a class; never part of code that runs
object PureConfigPlaceholder {
  @compileTimeOnly(
    "No ConfigReader or ConfigWriter of an enum in scope or in its companion: mix in KebsPureConfigEnums to read and write it by its name, or KebsPureConfigValueEnums if it is a value enum, or import from an object that does, or define or import an implicit ConfigReader or ConfigWriter of it"
  )
  def noEnumInstance[A]: A = throw new IllegalStateException("No instance")
}
