package kebstest

import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade
import pureconfig.{ConfigReader, ConfigSource, ConfigWriter}

// outside kebs's packages, as a user's code is: inside, Scala 2 takes the implicits of the package object before those of an imported object
class PureConfigEnumNamingTests extends EnumNamingSpec {
  private def wireOf(reader: ConfigReader[Shade], writer: ConfigWriter[Shade]): Wire = new Wire {
    override def write(shade: Shade): String               = writer.to(shade).unwrapped.toString
    override def read(name: String): Either[String, Shade] =
      ConfigSource.string(s"""key = "$name"""").at("key").load[Shade](reader).left.map(_.head.description)
  }
  private def wire(protocol: KebsPureConfig): Wire = {
    import protocol._
    wireOf(implicitly[ConfigReader[Shade]], implicitly[ConfigWriter[Shade]])
  }

  protected def default: Wire                        = wire(new KebsPureConfig {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsPureConfig { override def kebsEnumNaming: EnumNaming = naming })
  protected def own(naming: EnumNaming): Wire        = {
    object Own extends KebsPureConfig {
      override def kebsEnumNaming: EnumNaming       = elsewhere
      implicit val shadeReader: ConfigReader[Shade] = namedEnumReader(Shade.enumLike, naming)
      implicit val shadeWriter: ConfigWriter[Shade] = namedEnumWriter(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[ConfigReader[Shade]], implicitly[ConfigWriter[Shade]])
  }
}
