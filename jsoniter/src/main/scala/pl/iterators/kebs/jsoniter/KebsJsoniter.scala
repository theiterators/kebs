package pl.iterators.kebs.jsoniter

import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.naming.Naming

/** All of KebsJsoniter but its implicit derivation: codecs come from deriveCodec. */
trait KebsJsoniterSemiauto extends KebsJsoniterDeriveCompat {
  // read through the protocol, not implicitly: another protocol imported in the same scope would make it ambiguous
  def kebsJsonConfig: JsonConfig = JsonConfig.default
}

trait KebsJsoniter extends KebsJsoniterSemiauto with KebsJsoniterAutoCompat

@deprecated(
  "extend KebsJsoniter and override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.snakeCase): the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsJsoniterSnakified extends KebsJsoniter {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase)
}

@deprecated(
  "extend KebsJsoniter and override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.capitalized): the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsJsoniterCapitalized extends KebsJsoniter {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.capitalized)
}
