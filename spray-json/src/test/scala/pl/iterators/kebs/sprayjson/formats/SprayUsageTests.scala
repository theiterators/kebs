package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.large._
import pl.iterators.kebs.testkit.nested._
import spray.json._

object SprayUsageTestDomain {
  object Protocol extends DefaultJsonProtocol with KebsSprayJson
  object Flat     extends DefaultJsonProtocol with KebsSprayJson with CaseClass1ToValueClass

  // a format derived in the arguments of a super constructor
  abstract class Repository[A](val name: String)(implicit val format: JsonFormat[A])
  import Protocol._
  object RecListRepository        extends Repository[RecList]("recList")(deriveFormat[RecList])
  object HasListRepository        extends Repository[HasList]("hasList")
  class AdtRepository(val n: Int) extends Repository[HasAdt]("hasAdt") {
    def this(json: String) = this(json.parseJson.convertTo[HasList].n)
  }

  final case class Generic[A](x: A, n: Int)

  sealed trait Special
  case object `my-case`                     extends Special
  final case class `other+case`(`f-f`: Int) extends Special

  final case class Hidden private (a: Int, b: Int = 3)
  object Hidden { def apply(a: Int, b: Int): Hidden = new Hidden(a, b.max(0)) }
  // neither the constructor nor the apply of these can be called here
  final case class Closed private (a: Int, b: Int)
  object Closed { private def apply(a: Int, b: Int): Closed = new Closed(a, b) }
  final case class Token private (value: String)
  object Token { private def apply(value: String): Token = new Token(value) }
  final case class Session(token: Token, n: Int)

  class Suite {
    object Domain {
      final case class Plain(a: Int, b: Int)
      final case class WithDefault(a: Int, b: String = "b")
      object WithDefault { def apply(a: Int): WithDefault = new WithDefault(a) }
      sealed trait Sum
      final case class Case(a: Int, b: Plain) extends Sum
      case object Object                      extends Sum
    }
    import Domain._
    val plain: RootJsonFormat[Plain]             = implicitly[RootJsonFormat[Plain]]
    val withDefault: RootJsonFormat[WithDefault] = implicitly[RootJsonFormat[WithDefault]]
    val sum: RootJsonFormat[Sum]                 = deriveFormat[Sum]
  }
  trait SuiteTrait {
    object Domain { final case class Plain(a: Int, b: Int) }
    def plain: RootJsonFormat[Domain.Plain] = implicitly[RootJsonFormat[Domain.Plain]]
  }
  val suite: Suite                                    = new Suite
  def fromOutside: RootJsonFormat[suite.Domain.Plain] = implicitly[RootJsonFormat[suite.Domain.Plain]]

  final case class Money(amount: Int, currency: String)
  final case class HasMoney(money: Money, n: Int)
  object MoneyProtocol extends DefaultJsonProtocol with KebsSprayJson {
    implicit val moneyConverter: InstanceConverter[Money, String] = InstanceConverter[Money, String](
      money => s"${money.amount} ${money.currency}",
      text => {
        val Array(amount, currency) = text.split(' ')
        Money(amount.toInt, currency)
      }
    )
  }

  object EarlyProtocol extends DefaultJsonProtocol with KebsSprayJson {
    val early: RootJsonFormat[HasList]      = deriveFormat[HasList]
    override val kebsJsonConfig: JsonConfig = JsonConfig.default
  }

  final case class Overloaded(value: String, n: Int)
  object Overloaded {
    def apply(value: CharSequence, n: Int): Overloaded = new Overloaded(s"overload:$value", n)
  }

  sealed trait Typed
  final case class Named(`type`: String) extends Typed
  object TypeProtocol                    extends DefaultJsonProtocol with KebsSprayJson {
    override def kebsJsonConfig: JsonConfig = JsonConfig.default.withDiscriminator("type")
  }
}

class SprayUsageTests extends AnyFunSuite with Matchers {
  import SprayUsageTestDomain._

  test("in the arguments of super constructors and auxiliary constructors") {
    RecListRepository.format.write(RecList(1, List(RecList(2, Nil)))).compactPrint shouldBe """{"kids":[{"kids":[],"v":2}],"v":1}"""
    HasListRepository.format.write(HasList(List(item), 1)).compactPrint shouldBe """{"n":1,"x":[{"n":1,"name":"i"}]}"""
    new AdtRepository("""{"n":7,"x":[]}""").n shouldBe 7
  }

  test("large sealed hierarchies") {
    import Protocol._
    val format = implicitly[RootJsonFormat[Large]]
    List[Large](C1(1, X1(2)), C150(3, X150(4)), O120).foreach(large => format.read(format.write(large)) shouldBe large)
  }

  test("an Option that is only known as a type parameter") {
    import Protocol._
    def genericFormat[A: JsonFormat]: RootJsonFormat[Generic[A]] = deriveFormat[Generic[A]]
    val format                                                   = genericFormat[Option[Int]]
    format.write(Generic(None, 1)).compactPrint shouldBe """{"n":1}"""
    format.write(Generic(Some(2), 1)).compactPrint shouldBe """{"n":1,"x":2}"""
    format.read("""{"n":1}""".parseJson) shouldBe Generic(None, 1)
    format.read("""{"n":1,"x":null}""".parseJson) shouldBe Generic(None, 1)
  }

  test("an implicit def that derives a generic type") {
    import Protocol._
    object Formats { implicit def generic[A: JsonFormat]: RootJsonFormat[Generic[A]] = deriveFormat[Generic[A]] }
    import Formats._
    implicitly[RootJsonFormat[Generic[Item]]].write(Generic(item, 1)).compactPrint shouldBe """{"n":1,"x":{"n":1,"name":"i"}}"""
  }

  test("case names that are not plain identifiers") {
    import Protocol._
    val format = implicitly[RootJsonFormat[Special]]
    format.write(`my-case`).compactPrint shouldBe """{"my-case":{}}"""
    format.write(`other+case`(1)).compactPrint shouldBe """{"other+case":{"f-f":1}}"""
    format.read("""{"my-case":{}}""".parseJson) shouldBe `my-case`
  }

  test("a private constructor with default values, read through the public apply") {
    import Protocol._
    val format = implicitly[RootJsonFormat[Hidden]]
    format.write(Hidden(1, 2)).compactPrint shouldBe """{"a":1,"b":2}"""
    format.read("""{"a":1,"b":-2}""".parseJson) shouldBe Hidden(1, 0)
  }

  // not built through Mirror.fromProduct, which the Scala team rules a leak (scala/scala3#27649)
  test("a case class with neither a constructor nor an apply to call is not derived") {
    import Protocol._
    assertDoesNotCompile("implicitly[RootJsonFormat[Closed]]")
  }

  test("a value class that cannot be built is not written as an object") {
    import Flat._
    assertDoesNotCompile("implicitly[RootJsonFormat[Session]]")
    assertDoesNotCompile("implicitly[JsonFormat[Token]]")
  }

  test("a case class with an InstanceConverter") {
    import MoneyProtocol._
    val money = Money(1, "x")
    implicitly[JsonFormat[Money]].write(money) shouldBe JsString("1 x")
    implicitly[JsonFormat[List[Money]]].write(List(money)).compactPrint shouldBe """["1 x"]"""
    implicitly[RootJsonFormat[HasMoney]].write(HasMoney(money, 1)).compactPrint shouldBe """{"money":"1 x","n":1}"""
    // a RootJsonFormat is that of an object
    implicitly[RootJsonFormat[Money]].write(money).compactPrint shouldBe """{"amount":1,"currency":"x"}"""
  }

  test("a config that is initialised after the format") {
    EarlyProtocol.early.write(HasList(List(item), 1)).compactPrint shouldBe """{"n":1,"x":[{"n":1,"name":"i"}]}"""
  }

  test("the companion apply that matches the fields exactly") {
    import Protocol._
    implicitly[RootJsonFormat[Overloaded]].read("""{"value":"a","n":1}""".parseJson).value shouldBe "a"
  }

  test("a field with the name of the discriminator") {
    import TypeProtocol._
    the[SerializationException] thrownBy implicitly[RootJsonFormat[Typed]].write(Named("n")) should have message
    "Named has a field 'type' of its own, so it cannot carry the 'type' discriminator"
  }

  test("classes and objects in an object inside a class or trait") {
    import suite.Domain._
    def roundTrip[A](value: A, json: String)(format: RootJsonFormat[A]) = {
      format.write(value).compactPrint shouldBe json
      format.read(json.parseJson) shouldBe value
    }
    roundTrip(Plain(1, 2), """{"a":1,"b":2}""")(suite.plain)
    roundTrip(Plain(1, 2), """{"a":1,"b":2}""")(fromOutside)
    roundTrip(WithDefault(1, "x"), """{"a":1,"b":"x"}""")(suite.withDefault)
    roundTrip[Sum](Case(1, Plain(2, 3)), """{"Case":{"a":1,"b":{"a":2,"b":3}}}""")(suite.sum)
    roundTrip[Sum](Object, """{"Object":{}}""")(suite.sum)
    val inTrait = new SuiteTrait {}
    roundTrip(inTrait.Domain.Plain(1, 2), """{"a":1,"b":2}""")(inTrait.plain)
  }
}
