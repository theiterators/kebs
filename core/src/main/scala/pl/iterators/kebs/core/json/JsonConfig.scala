package pl.iterators.kebs.core.json

import pl.iterators.kebs.core.naming.Naming

sealed trait NoneHandling
object NoneHandling {
  case object WriteNull extends NoneHandling
  case object Omit      extends NoneHandling
}

// not a case class, so that a setting can be added without breaking binary compatibility
final class JsonConfig private (
    val fieldNaming: Naming,
    val constructorNaming: Naming,
    val noneHandling: NoneHandling,
    val useDefaults: Boolean,
    val discriminator: Option[String]
) {
  def withFieldNaming(naming: Naming): JsonConfig          = copy(fieldNaming = naming)
  def withConstructorNaming(naming: Naming): JsonConfig    = copy(constructorNaming = naming)
  def withNoneHandling(handling: NoneHandling): JsonConfig = copy(noneHandling = handling)
  def withDefaults: JsonConfig                             = copy(useDefaults = true)
  def withoutDefaults: JsonConfig                          = copy(useDefaults = false)
  def withDiscriminator(field: String): JsonConfig         = copy(discriminator = Some(field))
  def withoutDiscriminator: JsonConfig                     = copy(discriminator = None)

  private def copy(
      fieldNaming: Naming = this.fieldNaming,
      constructorNaming: Naming = this.constructorNaming,
      noneHandling: NoneHandling = this.noneHandling,
      useDefaults: Boolean = this.useDefaults,
      discriminator: Option[String] = this.discriminator
  ): JsonConfig = new JsonConfig(fieldNaming, constructorNaming, noneHandling, useDefaults, discriminator)

  override def toString: String =
    s"JsonConfig(fieldNaming = $fieldNaming, constructorNaming = $constructorNaming, noneHandling = $noneHandling, " +
      s"useDefaults = $useDefaults, discriminator = $discriminator)"
}

object JsonConfig {
  val default: JsonConfig = new JsonConfig(Naming.identity, Naming.identity, NoneHandling.WriteNull, useDefaults = false, None)
}
