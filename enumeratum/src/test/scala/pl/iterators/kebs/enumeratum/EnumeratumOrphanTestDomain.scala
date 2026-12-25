package pl.iterators.kebs.enumeratum

import enumeratum.EnumEntry

object EnumeratumOrphanTestDomain {
  sealed trait Orphan extends EnumEntry
  case object O1      extends Orphan
  case object O2      extends Orphan
}
