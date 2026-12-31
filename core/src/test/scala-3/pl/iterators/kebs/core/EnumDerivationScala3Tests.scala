package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumSupportTrait, ValueEnumLike, ValueEnumLikeEntry}

import scala.compiletime.testing.typeCheckErrors

object EnumDerivationScala3TestDomain {
  enum Color { case Red, DarkBlue, Green }

  enum Shape {
    case Circle(radius: Double)
    case Dot
  }

  // an entryName counts more than being an enum
  enum Mode {
    case Fast, Slow
    def entryName: String = toString.toLowerCase
  }

  // no parentheses: a method that takes no parameter list
  enum Hex(val code: String) {
    case Red   extends Hex("f00")
    case Green extends Hex("0f0")
    override def toString: String = code
  }

  object Sized extends Enumeration {
    final case class Size(cm: Int) extends super.Val { override def toString: String = s"$cm cm" }
    val Small: Size = Size(10)
    val Large: Size = Size(20)
  }

  // Hovercraft is a case of two sealed parents
  sealed trait Vehicle { def entryName: String = toString.toLowerCase }
  sealed trait LandVehicle extends Vehicle
  sealed trait Watercraft  extends Vehicle
  case object Hovercraft   extends LandVehicle with Watercraft
  case object Car          extends LandVehicle

  enum Rank(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Low  extends Rank(1)
    case High extends Rank(2)
  }

  class Cake {
    enum Layer { case Sponge, Cream }
  }

  // the same support trait of kebs 2, in two objects
  object OneProtocol {
    implicit def kebsEnumInScope: EnumSupportTrait.KebsEnum[Any] = EnumSupportTrait.KebsEnum
  }
  object OtherProtocol {
    implicit def kebsEnumInScope: EnumSupportTrait.KebsEnum[Any] = EnumSupportTrait.KebsEnum
  }
}

class EnumDerivationScala3Tests extends AnyFunSuite with Matchers {
  import EnumDerivationScala3TestDomain.*
  import EnumDerivationTestDomain.*

  test("an enum: its cases in the order they are declared in, named by toString") {
    val colors = implicitly[EnumLike[Color]]
    colors.values shouldBe List(Color.Red, Color.DarkBlue, Color.Green)
    colors.names shouldBe List("Red", "DarkBlue", "Green")
  }

  test("an enum with a case that has parameters is no enum for kebs, and no error") {
    implicitly[PickEnum[Shape]].chosen shouldBe "fallback"
    typeCheckErrors("EnumLike.ofScalaEnum[Shape]").map(_.message).mkString should include("must be an enum whose cases are all objects")
  }

  test("an enum that overrides toString without parentheses is named by it") {
    implicitly[PickEnum[Hex]].chosen shouldBe "enum"
    implicitly[EnumLike[Hex]].names shouldBe List("f00", "0f0")
    implicitly[EnumLike[Hex]].withNameOption("0f0") shouldBe Some(Hex.Green)
  }

  test("an Enumeration with values that override toString without parentheses is named by it") {
    implicitly[PickEnum[Sized.Size]].chosen shouldBe "enum"
    implicitly[EnumLike[Sized.Size]].names shouldBe List("10 cm", "20 cm")
  }

  test("an entry of two sealed parents is listed once") {
    implicitly[EnumLike[Vehicle]].names shouldBe List("hovercraft", "car")
  }

  test("an enum with an entryName is named by it") {
    implicitly[EnumLike[Mode]].names shouldBe List("fast", "slow")
  }

  test("an enum with a value is an enum and a value enum") {
    implicitly[EnumLike[Rank]].names shouldBe List("Low", "High")
    implicitly[ValueEnumLike[Int, Rank]].values shouldBe List(Rank.Low, Rank.High)
    implicitly[PickValueEnum[Rank]].chosen shouldBe "value enum"
  }

  test("where a support trait of kebs 2 is in scope, kebs finds no enum by itself") {
    import Kebs2Enumeratum.*
    implicitly[PickEnum[Color]].chosen shouldBe "fallback"
    implicitly[PickEnum[Mode]].chosen shouldBe "fallback"
    implicitly[PickEnum[Rank]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Rank]].chosen shouldBe "fallback"
    typeCheckErrors("EnumLike.ofScalaEnum[Color]").map(_.message).mkString should include("a support trait of kebs 2")
  }

  test("a support trait of kebs 2 that two imported objects have is in scope, too") {
    import OneProtocol.*
    import OtherProtocol.*
    implicitly[PickEnum[Color]].chosen shouldBe "fallback"
    implicitly[PickValueEnum[Rank]].chosen shouldBe "fallback"
  }

  test("an abstract enum type is no enum") {
    def pick[E <: scala.reflect.Enum]: PickEnum[E] = implicitly[PickEnum[E]]
    pick[Color].chosen shouldBe "fallback"
  }

  test("an enum declared in a class") {
    val cake = new Cake
    implicitly[EnumLike[cake.Layer]].names shouldBe List("Sponge", "Cream")
  }

  // as with kebs-enumeratum on Scala 3, and in kebs 2
  test("a sealed type with an entryName and no companion with values: its objects") {
    val trees = implicitly[EnumLike[Tree]]
    trees.values shouldBe List(Oak, Pine)
    trees.names shouldBe List("oak", "pine")
  }

  test("so are those of a companion whose values are no sequence of the type, and of a part of a hierarchy") {
    implicitly[EnumLike[Season]].names shouldBe List("summer", "winter")
    implicitly[EnumLike[Metal.Noble]].names shouldBe List("gold")
  }

  test("a sealed type inside a class, and one with an overloaded entryName, are no enums") {
    val garden = new Garden
    implicitly[PickEnum[garden.Flower]].chosen shouldBe "fallback"
    implicitly[PickEnum[Coin]].chosen shouldBe "fallback"
  }
}
