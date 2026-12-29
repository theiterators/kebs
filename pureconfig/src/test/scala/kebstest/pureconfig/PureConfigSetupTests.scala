package kebstest.pureconfig

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.{CaseClass1ToValueClass, ValueClass}
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.pureconfig.enums.KebsPureConfigEnums
import pl.iterators.kebs.testkit.model.Color
import pureconfig.generic.semiauto._
import pureconfig.{ConfigReader, ConfigSource}

trait Conventions  extends KebsPureConfig with KebsPureConfigEnums
object Conventions extends Conventions

object Imported {
  import Conventions._
  final case class Settings(color: Color, others: List[Color])
  object Settings { implicit val reader: ConfigReader[Settings] = deriveReader[Settings] }
}

object InCompanion {
  final case class Settings(color: Color, others: List[Color])
  object Settings extends Conventions { implicit val reader: ConfigReader[Settings] = deriveReader[Settings] }
}

object EveryClassAValueClass {
  object Conf extends KebsPureConfig with CaseClass1ToValueClass
  import Conf._
  final case class Disk(root: String)
  object Disk { implicit val reader: ConfigReader[Disk] = deriveReader[Disk] }
  final case class Storage(disk: Disk, replicas: Int)
  object Storage { implicit val reader: ConfigReader[Storage] = deriveReader[Storage] }
}

object MarkedValueClasses {
  object Conf extends KebsPureConfig
  import Conf._
  final case class Port(number: Int)
  object Port { implicit val valueClass: ValueClass[Port] = ValueClass.derived }
  final case class Disk(root: String)
  object Disk { implicit val reader: ConfigReader[Disk] = deriveReader[Disk] }
  final case class Storage(disk: Disk, port: Port)
  object Storage { implicit val reader: ConfigReader[Storage] = deriveReader[Storage] }
}

// what docs/pureconfig.md says of where the object with kebs' instances goes
class PureConfigSetupTests extends AnyFunSuite with Matchers {
  private val colors = "color = red, others = [darkBlue]"

  test("the object is imported where the reader is derived") {
    ConfigSource.string(colors).load[Imported.Settings] shouldBe Right(Imported.Settings(Color.Red, List(Color.DarkBlue)))
  }

  test("a package object has the instances for the classes of its package") {
    ConfigSource.string(colors).load[inpackage.Settings] shouldBe Right(inpackage.Settings(Color.Red, List(Color.DarkBlue)))
  }

  test("the companion of the class has the instances") {
    ConfigSource.string(colors).load[InCompanion.Settings] shouldBe Right(InCompanion.Settings(Color.Red, List(Color.DarkBlue)))
  }

  test("with CaseClass1ToValueClass, a section with one key is read as the bare value, also if its class has a reader") {
    import EveryClassAValueClass._
    ConfigSource.string("disk { root = x }, replicas = 2").load[Storage].isLeft shouldBe true
    ConfigSource.string("disk = x, replicas = 2").load[Storage] shouldBe Right(Storage(Disk("x"), 2))
  }

  test("with the value classes marked one by one, a section with one key stays a section") {
    import MarkedValueClasses._
    ConfigSource.string("disk { root = x }, port = 80").load[Storage] shouldBe Right(Storage(Disk("x"), Port(80)))
  }
}
