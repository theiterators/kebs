package kebstest.pureconfig.inpackage

import pl.iterators.kebs.testkit.model.Color
import pureconfig.ConfigReader
import pureconfig.generic.semiauto._

final case class Settings(color: Color, others: List[Color])
object Settings { implicit val reader: ConfigReader[Settings] = deriveReader[Settings] }
