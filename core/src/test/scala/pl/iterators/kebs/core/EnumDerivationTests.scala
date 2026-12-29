package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumSupportTrait, ValueEnumLike, ValueEnumLikeEntry}

object EnumDerivationTestDomain {
  object Priority extends Enumeration {
    type Priority = Value
    val Low, Mid, High = Value
  }

  // what an Enumeratum enum is for kebs-core, which does not depend on Enumeratum
  sealed abstract class Fruit(val entryName: String)
  object Fruit {
    case object Apple  extends Fruit("apple")
    case object Banana extends Fruit("banana")
    case object Cherry extends Fruit("cherry")
    val values: IndexedSeq[Fruit] = Vector(Cherry, Apple)
  }

  // the name is a method, and it has no companion with values
  sealed trait Tree { def entryName: String = toString.toLowerCase }
  case object Oak  extends Tree
  case object Pine extends Tree

  // the values of the companion are of no use
  sealed trait Season { def entryName: String }
  object Season       {
    case object Summer extends Season { def entryName: String = "summer" }
    case object Winter extends Season { def entryName: String = "winter" }
    val values: Map[String, Season] = Map("summer" -> Summer, "winter" -> Winter)
  }

  class Garden {
    sealed trait Flower { def entryName: String }
    object Flower       {
      case object Rose extends Flower { def entryName: String = "rose" }
      val values: List[Flower] = List(Rose)
    }
  }

  sealed trait Coin { def entryName: String; def entryName(language: String): String = language }
  object Coin       {
    case object Penny extends Coin { def entryName: String = "penny" }
    val values: List[Coin] = List(Penny)
  }

  // an entryName does not make an enum of a type with a case that is no object
  sealed trait Parcel { def entryName: String }
  case object Letter                extends Parcel { def entryName: String = "letter" }
  final case class Box(weight: Int) extends Parcel { def entryName: String = "box"    }

  // neither does a companion with values make one of a type that is not sealed, or that has a case that is no object
  final case class Country(entryName: String, code: Int)
  object Country { val values: List[Country] = List(Country("pl", 48)) }

  trait Plugin  { def entryName: String }
  object Plugin {
    object Audit extends Plugin { def entryName: String = "audit" }
    val values: List[Plugin] = List(Audit)
  }

  sealed trait Figure { def entryName: String }
  object Figure       {
    case object Dot                    extends Figure { def entryName: String = "dot"    }
    final case class Circle(r: Double) extends Figure { def entryName: String = "circle" }
    val values: List[Figure] = List(Dot)
  }

  // the class among the cases has the name of an object among them
  sealed trait Tool { def entryName: String }
  object Tool       {
    object Hand { final case class Saw(teeth: Int) extends Tool { def entryName: String = "hand saw" } }
    case object Saw extends Tool { def entryName: String = "saw" }
    val values: List[Tool] = List(Saw)
  }

  // objects need not be case objects, nor direct children of the type
  sealed trait Metal { def entryName: String }
  object Metal       {
    sealed trait Noble extends Metal
    object Gold        extends Noble { def entryName: String = "gold" }
    object Iron        extends Metal { def entryName: String = "iron" }
    val values: List[Metal] = List(Gold, Iron)
  }

  // Bat is a case of two sealed parents
  sealed trait Animal extends ValueEnumLikeEntry[Int]
  sealed trait Mammal extends Animal
  sealed trait Flyer  extends Animal
  case object Bat     extends Mammal with Flyer { val value: Int = 1 }
  case object Dog     extends Mammal            { val value: Int = 2 }

  // two entries with one simple name
  sealed trait Brew extends ValueEnumLikeEntry[Int]
  object Brew {
    object Hot  { case object Tea extends Brew { val value: Int = 1 } }
    object Iced { case object Tea extends Brew { val value: Int = 2 } }
  }

  // values of a class of its own among the others
  object Mixed extends Enumeration {
    final case class Numbered(n: Int) extends super.Val
    val One: Numbered = Numbered(1)
    val Other: Value  = Value
    val Two: Numbered = Numbered(2)
  }

  sealed trait Plain
  case object P1 extends Plain
  case object P2 extends Plain

  final case class Point(x: Int, y: Int)

  sealed abstract class Level(val value: Int) extends ValueEnumLikeEntry[Int]
  object Level {
    case object Low  extends Level(1)
    case object High extends Level(2)
  }

  sealed abstract class Grade(val value: String) extends ValueEnumLikeEntry[String]
  object Grade {
    case object A extends Grade("a")
    case object B extends Grade("b")
    val values: List[Grade] = List(B)
  }

  final case class Score(value: Int) extends ValueEnumLikeEntry[Int]

  final case class Points(value: Int) extends ValueEnumLikeEntry[Int]
  object Points { val values: List[Points] = List(Points(1), Points(2)) }

  sealed trait Fee extends ValueEnumLikeEntry[Int]
  object Fee {
    case object Free                  extends Fee { val value: Int = 0 }
    final case class Paid(value: Int) extends Fee
    val values: List[Fee] = List(Free)
  }

  // instances of its own, in the companion
  sealed abstract class Flag(val value: Int, val entryName: String) extends ValueEnumLikeEntry[Int]
  object Flag {
    case object On  extends Flag(1, "on")
    case object Off extends Flag(0, "off")
    val values: List[Flag]                         = List(On, Off)
    implicit val names: EnumLike[Flag]             = EnumLike(List(On), _ => "own")
    implicit val entries: ValueEnumLike[Int, Flag] = ValueEnumLike[Int, Flag](List(Off))
  }

  // what KebsEnum and KebsEnumeratum of kebs 2 put in scope
  object Kebs2Enums {
    implicit def kebsEnumInScope: EnumSupportTrait.KebsEnum[Any] = EnumSupportTrait.KebsEnum
  }
  object Kebs2Enumeratum {
    implicit def kebsEnumeratumInScope: EnumSupportTrait.KebsEnumeratum[Any] = EnumSupportTrait.KebsEnumeratum
  }
  object OtherKebs2Enums {
    implicit def kebsEnumInScope: EnumSupportTrait.KebsEnum[Any] = EnumSupportTrait.KebsEnum
  }

  // enum codecs are searched like this: no instance must mean the fallback, never a compile error
  final class PickEnum[A](val chosen: String)
  trait LowPriorityPickEnum {
    implicit def fallback[A]: PickEnum[A] = new PickEnum[A]("fallback")
  }
  object PickEnum extends LowPriorityPickEnum {
    implicit def enumBased[A](implicit e: EnumLike[A]): PickEnum[A] = new PickEnum[A]("enum")
  }

  final class PickValueEnum[A](val chosen: String)
  trait LowPriorityPickValueEnum {
    implicit def fallback[A]: PickValueEnum[A] = new PickValueEnum[A]("fallback")
  }
  object PickValueEnum extends LowPriorityPickValueEnum {
    implicit def valueEnumBased[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E]): PickValueEnum[E] =
      new PickValueEnum[E]("value enum")
  }
}

// kebs finds enums by itself: nothing is mixed in or imported here
class EnumDerivationTests extends AnyFunSuite with Matchers {
  import EnumDerivationTestDomain._

  test("a scala.Enumeration: its values in the order of their ids, named by toString") {
    val priorities = implicitly[EnumLike[Priority.Value]]
    priorities.values shouldBe List(Priority.Low, Priority.Mid, Priority.High)
    priorities.names shouldBe List("Low", "Mid", "High")
    implicitly[EnumLike[Priority.Priority]].values shouldBe Priority.values.toList
  }

  test("an abstract Enumeration#Value is no enum") {
    def pick[E <: Enumeration#Value]: PickEnum[E] = implicitly[PickEnum[E]]
    pick[Priority.Value].chosen shouldBe "fallback"
    implicitly[PickEnum[Enumeration#Value]].chosen shouldBe "fallback"
    implicitly[PickEnum[Priority.Value]].chosen shouldBe "enum"
  }

  test("a sealed type with an entryName and a companion with values: those values, named by entryName") {
    val fruits = implicitly[EnumLike[Fruit]]
    fruits.values shouldBe List(Fruit.Cherry, Fruit.Apple)
    fruits.names shouldBe List("cherry", "apple")
    fruits.withNameOption("banana") shouldBe None
  }

  test("an entryName does not make an enum of a type with a case that is no object") {
    implicitly[PickEnum[Parcel]].chosen shouldBe "fallback"
  }

  test("nor do an entryName and a companion with values, where the type is not sealed or a case is no object") {
    implicitly[PickEnum[Country]].chosen shouldBe "fallback"
    implicitly[PickEnum[Plugin]].chosen shouldBe "fallback"
    implicitly[PickEnum[Figure]].chosen shouldBe "fallback"
    implicitly[PickEnum[Tool]].chosen shouldBe "fallback"
  }

  test("a sealed type of objects that are no case objects, in a hierarchy, is an enum") {
    implicitly[EnumLike[Metal]].names shouldBe List("gold", "iron")
  }

  test("an Enumeration with values of a class of its own: the enum of that class has those values only") {
    implicitly[EnumLike[Mixed.Numbered]].values shouldBe List(Mixed.One, Mixed.Two)
    implicitly[EnumLike[Mixed.Value]].values shouldBe List(Mixed.One, Mixed.Other, Mixed.Two)
  }

  test("a sealed type of objects without an entryName, a case class and a String are no enums") {
    implicitly[PickEnum[Plain]].chosen shouldBe "fallback"
    implicitly[PickEnum[Point]].chosen shouldBe "fallback"
    implicitly[PickEnum[String]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Plain]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Fruit]].chosen shouldBe "fallback"
  }

  test("a sealed type of objects with a value: the objects in the order they are declared in") {
    val levels = implicitly[ValueEnumLike[Int, Level]]
    levels.values shouldBe List(Level.Low, Level.High)
    levels.withValue(2) shouldBe Level.High
    implicitly[PickValueEnum[Level]].chosen shouldBe "value enum"
  }

  test("a value enum with values in its companion: those values") {
    implicitly[ValueEnumLike[String, Grade]].values shouldBe List(Grade.B)
  }

  test("a case class with a value is no value enum") {
    implicitly[PickValueEnum[Score]].chosen shouldBe "fallback"
  }

  test("a companion with values does not make a value enum of a case class, or of a type with a case that is no object") {
    implicitly[PickValueEnum[Points]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Fee]].chosen shouldBe "fallback"
  }

  test("a case of two sealed parents is one entry") {
    implicitly[ValueEnumLike[Int, Animal]].values shouldBe List(Bat, Dog)
  }

  test("two entries with the same simple name are two entries") {
    implicitly[ValueEnumLike[Int, Brew]].values shouldBe List(Brew.Hot.Tea, Brew.Iced.Tea)
  }

  test("an instance in the companion of the type wins") {
    implicitly[EnumLike[Flag]].names shouldBe List("own")
    implicitly[ValueEnumLike[Int, Flag]].values shouldBe List(Flag.Off)
  }

  test("an instance in scope wins") {
    implicit val local: EnumLike[Fruit]            = EnumLike(List(Fruit.Banana), _ => "local")
    implicit val levels: ValueEnumLike[Int, Level] = ValueEnumLike[Int, Level](List(Level.High))
    implicitly[EnumLike[Fruit]].names shouldBe List("local")
    implicitly[ValueEnumLike[Int, Level]].values shouldBe List(Level.High)
  }

  test("where a support trait of kebs 2 is in scope, kebs finds no enum by itself") {
    import Kebs2Enums._
    implicitly[PickEnum[Priority.Value]].chosen shouldBe "fallback"
    implicitly[PickEnum[Fruit]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Level]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Grade]].chosen shouldBe "fallback"
  }

  test("where two support traits of kebs 2 are in scope, from two objects, kebs finds no enum by itself") {
    import Kebs2Enums._
    import Kebs2Enumeratum._
    implicitly[PickEnum[Priority.Value]].chosen shouldBe "fallback"
    implicitly[PickEnum[Fruit]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Level]].chosen shouldBe "fallback"
  }

  test("where one support trait of kebs 2 is in scope from two objects, kebs finds no enum by itself") {
    import Kebs2Enums._
    import OtherKebs2Enums._
    implicitly[PickEnum[Priority.Value]].chosen shouldBe "fallback"
    implicitly[PickEnum[Fruit]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Level]].chosen shouldBe "fallback"
  }

  test("where a support trait of kebs 2 is in scope, an instance in the companion and one in scope are found") {
    import Kebs2Enums._
    implicit val local: EnumLike[Fruit] = EnumLike(List(Fruit.Banana), _ => "local")
    implicitly[EnumLike[Fruit]].names shouldBe List("local")
    implicitly[EnumLike[Flag]].names shouldBe List("own")
    implicitly[ValueEnumLike[Int, Flag]].values shouldBe List(Flag.Off)
  }

  test("the derivations can be called by name") {
    EnumLike.ofEnumeration[Priority.Value].names shouldBe List("Low", "Mid", "High")
    EnumLike.ofEntryName[Fruit].names shouldBe List("cherry", "apple")
    ValueEnumLike.ofValueEnum[Int, Level].values shouldBe List(Level.Low, Level.High)
  }
}
