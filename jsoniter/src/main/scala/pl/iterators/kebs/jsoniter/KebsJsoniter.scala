package pl.iterators.kebs.jsoniter

import pl.iterators.kebs.core.json.JsonConfig

/** All of KebsJsoniter but its implicit derivation: codecs come from deriveCodec. */
trait KebsJsoniterSemiauto extends KebsJsoniterDeriveCompat {
  // read through the protocol, not implicitly: another protocol imported in the same scope would make it ambiguous
  def kebsJsonConfig: JsonConfig = JsonConfig.default
}

trait KebsJsoniter extends KebsJsoniterSemiauto with KebsJsoniterAutoCompat
