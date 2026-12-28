package pl.iterators.kebs.enumtests

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enums.{KebsEnum, KebsValueEnum, PickEnumLike}

// Outside pl.iterators.kebs.enums: its package object has the support traits, which code and types of that package see.
object EnumsWithoutSupportTestDomain {
  object Star extends Enumeration {
    val Sun, Vega = Value
  }

  sealed abstract class Moon(val value: Int) extends ValueEnumLikeEntry[Int]
  object Moon {
    case object Io     extends Moon(1)
    case object Europa extends Moon(2)
  }

  // what an Enumeratum enum is for kebs-core
  sealed abstract class Comet(val entryName: String)
  object Comet {
    case object Halley extends Comet("halley")
    val values: List[Comet] = List(Halley)
  }

  sealed trait Plain
  case object P1 extends Plain

  // an object of kebs 2 that has its enums in it: it is in their implicit scope
  object Kebs2Domain extends KebsEnum {
    object Signal extends Enumeration {
      val Red, Green = Value
    }

    sealed abstract class Asteroid(val entryName: String)
    object Asteroid {
      case object Ceres extends Asteroid("ceres")
      val values: List[Asteroid] = List(Ceres)
    }
  }

  final class PickValueEnumLike[A](val chosen: String)
  trait LowPriorityPickValueEnumLike {
    implicit def fallback[A]: PickValueEnumLike[A] = new PickValueEnumLike[A]("fallback")
  }
  object PickValueEnumLike extends LowPriorityPickValueEnumLike {
    implicit def valueEnumBased[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E]): PickValueEnumLike[E] =
      new PickValueEnumLike[E]("value enum")
  }
}

class EnumsWithoutSupportTests extends AnyFunSuite with Matchers {
  import EnumsWithoutSupportTestDomain._

  test("without a support trait, enums and value enums of every kind are found") {
    implicitly[EnumLike[Star.Value]].names shouldBe List("Sun", "Vega")
    implicitly[EnumLike[Comet]].names shouldBe List("halley")
    implicitly[ValueEnumLike[Int, Moon]].values shouldBe List(Moon.Io, Moon.Europa)
    implicitly[PickEnumLike[Plain]].chosen shouldBe "fallback"
  }
}

// the import of kebs 2
class EnumsWithThePackageImportedTests extends AnyFunSuite with Matchers {
  import EnumsWithoutSupportTestDomain._
  import pl.iterators.kebs.enums._

  test("with pl.iterators.kebs.enums._ imported, its enums are found, and no enum of another kind") {
    implicitly[PickEnumLike[Star.Value]].chosen shouldBe "enum"
    implicitly[PickValueEnumLike[Moon]].chosen shouldBe "value enum"
    implicitly[PickEnumLike[Comet]].chosen shouldBe "fallback"
  }
}

// the object is in the implicit scope of the types declared in it
class EnumsOfAnObjectWithKebsEnumTests extends AnyFunSuite with Matchers {
  import EnumsWithoutSupportTestDomain.Kebs2Domain

  test("for a type declared in an object that has KebsEnum, the enums are those of the trait") {
    implicitly[PickEnumLike[Kebs2Domain.Asteroid]].chosen shouldBe "fallback"
  }
}

// as in kebs 2: the support traits in scope say which enums there are
class EnumsWithKebsEnumTests extends AnyFunSuite with Matchers with KebsEnum {
  import EnumsWithoutSupportTestDomain._

  test("with KebsEnum alone, its enums are found, and no value enum and no enum of another kind") {
    implicitly[PickEnumLike[Star.Value]].chosen shouldBe "enum"
    implicitly[PickValueEnumLike[Moon]].chosen shouldBe "fallback"
    implicitly[PickEnumLike[Comet]].chosen shouldBe "fallback"
  }
}

class EnumsWithKebsEnumAndKebsValueEnumTests extends AnyFunSuite with Matchers with KebsEnum with KebsValueEnum {
  import EnumsWithoutSupportTestDomain._

  test("with KebsEnum and KebsValueEnum, their enums are found, and no enum of another kind") {
    implicitly[PickEnumLike[Star.Value]].chosen shouldBe "enum"
    implicitly[PickValueEnumLike[Moon]].chosen shouldBe "value enum"
    implicitly[PickEnumLike[Comet]].chosen shouldBe "fallback"
  }
}
