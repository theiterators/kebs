package pl.iterators.kebs

import spray.json.DefaultJsonProtocol

package object sprayjson extends KebsSprayJson with DefaultJsonProtocol {
  object snakified   extends KebsSprayJsonSnakified with DefaultJsonProtocol
  object capitalized extends KebsSprayJsonCapitalized with DefaultJsonProtocol
  object semiauto    extends KebsSprayJsonSemiauto with DefaultJsonProtocol

  @deprecated("Use pl.iterators.kebs.sprayjson.enums.KebsSprayJsonEnums", "3.0.0")
  type KebsSprayJsonEnums = enums.KebsSprayJsonEnums
  @deprecated("Use pl.iterators.kebs.sprayjson.enums.KebsSprayJsonValueEnums", "3.0.0")
  type KebsSprayJsonValueEnums = enums.KebsSprayJsonValueEnums
}
