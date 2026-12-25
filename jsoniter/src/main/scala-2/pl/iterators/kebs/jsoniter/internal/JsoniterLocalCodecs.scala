package pl.iterators.kebs.jsoniter.internal

import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.jsoniter.KebsJsoniterMacros

import scala.annotation.compileTimeOnly
import scala.language.experimental.macros

// called by the code the entry points generate
object JsoniterLocalCodecs {
  def level[T](config: JsonConfig): JsonValueCodec[T] = macro KebsJsoniterMacros.level[T]
  def existing[T]: JsonValueCodec[T] = macro KebsJsoniterMacros.existing[T]

  @compileTimeOnly(
    "JsonCodecMaker cannot use a codec that kebs derives implicitly. Define the codec of each nested type that kebs is to derive as a value before this call: implicit val codec: JsonValueCodec[X] = deriveCodec[X]"
  )
  def insideJsonCodecMaker[T]: JsonValueCodec[T] = throw new IllegalStateException("Not derived")
}
