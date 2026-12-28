package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg._
import pl.iterators.kebs.slick.KebsSlickSupport

object EnumProfiles {
  trait DefaultDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums
  }
  object DefaultDriver extends DefaultDriver

  // the one trait of kebs 2
  trait LegacyDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits
  }
  object LegacyDriver extends LegacyDriver

  trait UppercaseDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsUppercaseEnumImplicits
  }
  object UppercaseDriver extends UppercaseDriver

  trait LowercaseDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsLowercaseEnumImplicits
  }
  object LowercaseDriver extends LowercaseDriver

  def mapped[T, U](driver: ExPostgresProfile)(columnType: Any): driver.MappedJdbcType[T, U] =
    columnType.asInstanceOf[driver.MappedJdbcType[T, U]]
}
