package pl.iterators.kebs.core.enums

/** How the object that mixes kebs traits in names enum entries, wherever it writes or reads them. */
trait KebsEnumNaming {
  def kebsEnumNaming: EnumNaming = EnumNaming.default
}

// One member for each usage, with the same name in every module: an object can name each differently.
// Each is kebsEnumNaming until it is overridden.

trait KebsJsonEnumNaming extends KebsEnumNaming {
  def kebsJsonEnumNaming: EnumNaming = kebsEnumNaming
}

trait KebsPathEnumNaming extends KebsEnumNaming {
  def kebsPathEnumNaming: EnumNaming = kebsEnumNaming
}

/** Query parameters and form fields. */
trait KebsQueryEnumNaming extends KebsEnumNaming {
  def kebsQueryEnumNaming: EnumNaming = kebsEnumNaming
}

trait KebsHeaderEnumNaming extends KebsEnumNaming {
  def kebsHeaderEnumNaming: EnumNaming = kebsEnumNaming
}

trait KebsSchemaEnumNaming extends KebsEnumNaming {
  def kebsSchemaEnumNaming: EnumNaming = kebsEnumNaming
}

trait KebsDatabaseEnumNaming extends KebsEnumNaming {
  def kebsDatabaseEnumNaming: EnumNaming = kebsEnumNaming
}

trait KebsConfigEnumNaming extends KebsEnumNaming {
  def kebsConfigEnumNaming: EnumNaming = kebsEnumNaming
}
