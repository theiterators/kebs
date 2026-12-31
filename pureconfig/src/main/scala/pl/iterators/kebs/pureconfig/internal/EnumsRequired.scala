package pl.iterators.kebs.pureconfig.internal

// for the macros of KebsPureConfigEnumsRequired: what they say, and whether one of them is searching
private[pureconfig] object EnumsRequired {
  def noEnumReader(entry: String): String = noEnum("ConfigReader", "read", entry)
  def noEnumWriter(entry: String): String = noEnum("ConfigWriter", "write", entry)

  def noValueEnumReader(entry: String): String = noValueEnum("ConfigReader", "read", entry)
  def noValueEnumWriter(entry: String): String = noValueEnum("ConfigWriter", "write", entry)

  private def noEnum(instance: String, verb: String, entry: String): String =
    s"No $instance of the enum $entry in scope or in its companion: mix in KebsPureConfigEnums to $verb it by its name, or KebsPureConfigValueEnums if it is a value enum, or import from an object that does, or define or import an implicit $instance of it"

  private def noValueEnum(instance: String, verb: String, entry: String): String =
    s"No $instance of the value enum $entry in scope or in its companion: mix in KebsPureConfigValueEnums to $verb it by its value, which has to have a $instance, or import from an object that does, or define or import an implicit $instance of it"

  // The macros search for the instance an enum has elsewhere. Inside that search they are no candidates: not the one that
  // searches, not the others, not the forwarders an export makes of them.
  private val searches = new ThreadLocal[Int] { override def initialValue(): Int = 0 }

  def isSearching: Boolean = searches.get > 0

  def searching[A](search: => A): A = {
    searches.set(searches.get + 1)
    try search
    finally searches.set(searches.get - 1)
  }
}
