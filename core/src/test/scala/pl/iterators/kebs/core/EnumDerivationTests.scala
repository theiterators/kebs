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

  // an entryName does not make an enum of a type with a case that is no object
  sealed trait Parcel { def entryName: String }
  case object Letter                extends Parcel { def entryName: String = "letter" }
  final case class Box(weight: Int) extends Parcel { def entryName: String = "box"    }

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
