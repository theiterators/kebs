package kebstest.pureconfig.exported

import kebstest.pureconfig.Conventions
import pl.iterators.kebs.testkit.model.Color
import pureconfig.ConfigReader

export Conventions.*

final case class Settings(color: Color, others: List[Color]) derives ConfigReader
