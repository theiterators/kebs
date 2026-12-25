package kebstest

import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade
import pureconfig.{ConfigReader, ConfigSource, ConfigWriter}

// outside kebs's packages, as a user's code is: inside, Scala 2 takes the implicits of the package object before those of an imported object
class PureConfigEnumNamingTests extends EnumNamingSpec {
  private def wire(protocol: KebsPureConfig): Wire = new Wire {
    import protocol._
    override def write(shade: Shade): String               = implicitly[ConfigWriter[Shade]].to(shade).unwrapped.toString
    override def read(name: String): Either[String, Shade] =
      ConfigSource.string(s"""key = "$name"""").at("key").load[Shade](implicitly[ConfigReader[Shade]]).left.map(_.head.description)
  }

  protected def default: Wire                        = wire(new KebsPureConfig {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsPureConfig { override def kebsEnumNaming: EnumNaming = naming })
}
