package pl.iterators.kebs.scalacheck

import org.scalacheck.Arbitrary
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.macros.internal.{EntryPointRole, FreshQuotes, JsonDerivationMacrosScala3, LocalInstances}
import pl.iterators.kebs.scalacheck.internal.{ArbitraryMacrosImpl, EntryPointErrors, RecursiveParts, StandardLibrary}

import scala.quoted.*

trait ScalacheckInstancesSupport {
  // transparent: where nothing is derived, the search goes on
  transparent inline implicit def kebsAutoArbitrary[T]: Arbitrary[T] = KebsArbitraryMacros.auto[T]
}

final private[scalacheck] class KebsArbitraryMacros(q: Quotes)
    extends hearth.MacroCommonsScala3(using q),
      JsonDerivationMacrosScala3,
      ArbitraryMacrosImpl {

  def auto[A](body: => A): A                 = implicitEntry(body)
  def needed[T: Type]: LocalInstances.Needed = untyped(neededArbitraries[T])
}

private[scalacheck] object KebsArbitraryMacros {
  transparent inline def auto[T]: Arbitrary[T]                = ${ autoImpl[T] }
  inline def derived[T]: Arbitrary[T]                         = ${ derivedImpl[T] }
  inline def level[T](inline recursive: String): Arbitrary[T] = ${ levelImpl[T]('recursive) }

  private def macros(using q: Quotes): KebsArbitraryMacros = new KebsArbitraryMacros(FreshQuotes(q))

  // by the symbol alone, before hearth is set up: this entry point is tried in every search for an Arbitrary
  private def isCandidate[T: Type](using q: Quotes): Boolean = {
    import q.reflect.*
    val symbol = TypeRepr.of[T].dealias.typeSymbol
    symbol.isClassDef && (symbol.flags.is(Flags.Case) || symbol.flags.is(Flags.Sealed)) &&
    !StandardLibrary.isLeftToScalaCheck(symbol.fullName)
  }

  def autoImpl[T: Type](using q: Quotes): Expr[Arbitrary[T]] =
    if (!isCandidate[T]) rejectNotDerived[T]
    else {
      val m = macros
      m.auto {
        if (!m.isDerived[T]) rejectNotDerived[T]
        else
          m.arbitraryRole[T] match {
            case EntryPointRole.Record => m.recordedArbitrary[T]
            // not transparent, so expanded after typing: here the search for this very instance is still open
            case EntryPointRole.Derive => '{ KebsArbitraryMacros.derived[T] }
            case _                     => quotes.reflect.report.errorAndAbort(EntryPointErrors.existing(Type.show[T]))
          }
      }
    }

  private def rejectNotDerived[T: Type](using Quotes): Nothing =
    quotes.reflect.report.errorAndAbort(EntryPointErrors.notDerived(Type.show[T]))

  def derivedImpl[T: Type](using q: Quotes): Expr[Arbitrary[T]] = {
    val m = macros
    m.auto(block[T](m, m.needed[T]))
  }

  private def block[T: Type](m: KebsArbitraryMacros, needed: LocalInstances.Needed)(using Quotes): Expr[Arbitrary[T]] =
    LocalInstances.block[Arbitrary[T]]('{ JsonConfig.default }, needed)(
      new LocalInstances.Define {
        def apply[X: Type](instance: LocalInstances.Untyped, config: Expr[JsonConfig])(using Quotes): LocalInstances.Definition[?] =
          new LocalInstances.Definition('{ KebsArbitraryMacros.level[X](${ Expr(RecursiveParts.write(instance.recursiveParts)) }) })
        override def ownLevel[X: Type](instance: LocalInstances.Untyped, config: Expr[JsonConfig])(using
            Quotes
        ): Option[LocalInstances.Definition[?]] = Some(new LocalInstances.Definition(m.arbitraryLevel[X](instance.recursiveParts)))
      }
    )(None)

  def levelImpl[T: Type](recursive: Expr[String])(using q: Quotes): Expr[Arbitrary[T]] =
    macros.arbitraryLevel[T](RecursiveParts.read(recursive.valueOrAbort))
}
