package pl.iterators.kebs.core.enums

/** How the object that mixes kebs traits in names enum entries, in every module: JSON, HTTP, database, configuration, OpenAPI. */
trait KebsEnumNaming {
  def kebsEnumNaming: EnumNaming = EnumNaming.default
}
