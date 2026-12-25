package pl.iterators.kebs.instances

import pl.iterators.kebs.instances.util.{CurrencyString, LocaleString, UUIDString}

trait UtilInstances extends CurrencyString with LocaleString with UUIDString

@deprecated(
  "extend the trait UtilInstances in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object UtilInstances extends UtilInstances
