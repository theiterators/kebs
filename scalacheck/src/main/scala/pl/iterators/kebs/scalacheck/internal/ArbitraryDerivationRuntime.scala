package pl.iterators.kebs.scalacheck.internal

import org.scalacheck.{Arbitrary, Gen}
import pl.iterators.kebs.core.macros.internal.LocalCodecs

import scala.util.control.NonFatal

// called by the code the entry points generate, so its binary API is kept across 3.x as the public one is
object ArbitraryDerivationRuntime {
  final class Values(values: Array[Any]) {
    def at[A](index: Int): A = values(index).asInstanceOf[A]
  }

  def singleton[T](value: T): Arbitrary[T] = Arbitrary(Gen.const(value))

  // codecs: the index of each field's Arbitrary (of the item, for options); divisors: of the size each field is generated at,
  // so that values that lead back to the type are finite; options: the fields that are Options of what their codec
  // generates, None at size 0. A value that the type rejects with an exception is not generated.
  def product[T](codecs: List[Int], divisors: List[Int], options: List[Int], local: LocalCodecs)(build: Values => T): Arbitrary[T] = {
    // the Arbitraries are taken when the first value is generated: they may be created only after this one
    lazy val gen = Gen
      .sequence[Vector[Any], Any](codecs.zip(divisors).zipWithIndex.map { case ((codec, divisor), field) =>
        val arbitrary = local.get[Arbitrary[Any]](codec).arbitrary
        if (options.contains(field)) Gen.sized(size => if (size <= 0) Gen.const(None) else optional(size, arbitrary))
        else if (divisor > 1) Gen.sized(size => Gen.resize(size / divisor, arbitrary))
        else arbitrary
      })
      .flatMap { values =>
        try Gen.const(build(new Values(values.toArray)))
        catch { case NonFatal(_) => Gen.fail }
      }
    Arbitrary(Gen.lzy(gen))
  }

  // recursive: the cases that lead back to the type; at size 0 only the others are generated
  def sum[T](cases: Int, recursive: List[Int], local: LocalCodecs): Arbitrary[T] = {
    lazy val all    = Vector.tabulate(cases)(index => local.get[Arbitrary[T]](index).arbitrary)
    lazy val finite = all.indices.filterNot(recursive.contains).map(all)
    Arbitrary(Gen.lzy(if (recursive.isEmpty) oneOf(all) else Gen.sized(size => if (size > 0) oneOf(all) else oneOf(finite))))
  }

  private def optional(size: Int, item: Gen[Any]): Gen[Option[Any]] =
    Gen.frequency(size -> Gen.resize(size / 2, item.map(Some(_))), 1 -> Gen.const(None))

  private def oneOf[T](gens: IndexedSeq[Gen[T]]): Gen[T] = gens.size match {
    case 0 => Gen.fail
    case 1 => gens.head
    case n => Gen.choose(0, n - 1).flatMap(gens)
  }
}
