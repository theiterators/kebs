package pl.iterators.kebs.instances

trait KebsInstances extends TimeInstances with UtilInstances with NetInstances

@deprecated(
  "extend the trait KebsInstances in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object KebsInstances extends KebsInstances
