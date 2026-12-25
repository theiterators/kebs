package pl.iterators.kebs.core.naming

// java.util.Locale does not link on this platform, and case conversion does not depend on a default locale
private[core] object PlatformCase {
  def lower(name: String): String = name.toLowerCase
  def upper(name: String): String = name.toUpperCase
}
