package pl.iterators.kebs.core.naming

import java.util.Locale

private[core] object PlatformCase {
  def lower(name: String): String = name.toLowerCase(Locale.ROOT)
  def upper(name: String): String = name.toUpperCase(Locale.ROOT)
}
