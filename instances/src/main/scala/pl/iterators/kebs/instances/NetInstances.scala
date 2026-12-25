package pl.iterators.kebs.instances

import pl.iterators.kebs.instances.net.URIString

trait NetInstances extends URIString

@deprecated(
  "extend the trait NetInstances in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object NetInstances extends NetInstances
