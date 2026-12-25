package pl.iterators.kebs.scalacheck

import org.scalacheck.Arbitrary
import pl.iterators.kebs.core.macros.internal.{EntryPointRole, JsonDerivationMacrosScala2}
import pl.iterators.kebs.scalacheck.internal.{ArbitraryMacrosImpl, EntryPointErrors, RecursiveParts, StandardLibrary}

import scala.language.experimental.macros
import scala.reflect.macros.whitebox

trait ScalacheckInstancesSupport {
  implicit def kebsAutoArbitrary[T]: Arbitrary[T] = macro KebsArbitraryMacros.auto[T]
}

final private[scalacheck] class KebsArbitraryMacros(val c: whitebox.Context)
    extends hearth.MacroCommonsScala2
    with JsonDerivationMacrosScala2
    with ArbitraryMacrosImpl {
  import c.universe.{Type => UType, _}

  private def rejectNotDerived(T: UType): Nothing = c.abort(c.enclosingPosition, EntryPointErrors.notDerived(T.toString))

  def auto[T: c.WeakTypeTag]: c.Expr[Arbitrary[T]] = {
    val T      = weakTypeOf[T]
    val symbol = T.typeSymbol
    if (!(symbol.isClass && (symbol.asClass.isCaseClass || symbol.asClass.isSealed))) rejectNotDerived(T)
    if (StandardLibrary.isLeftToScalaCheck(symbol.fullName)) rejectNotDerived(T)
    implicitEntry {
      if (!isDerived[T]) rejectNotDerived(T)
      arbitraryRole[T] match {
        case EntryPointRole.Record => recordedArbitrary[T]
        case EntryPointRole.Derive => block[T](neededArbitraries[T])
        case _                     => c.abort(c.enclosingPosition, EntryPointErrors.existing(T.toString))
      }
    }
  }

  private def block[T: c.WeakTypeTag](needed: => Needed): c.Expr[Arbitrary[T]] =
    c.Expr[Arbitrary[T]](unlessInsideSearch(ownSearches = 1, weakTypeOf[Arbitrary[T]]) {
      localInstances(q"_root_.pl.iterators.kebs.core.json.JsonConfig.default", needed, rootName = None) { (instance, _, tpe) =>
        val recursive = RecursiveParts.write(instance.recursiveParts)
        (
          tq"_root_.org.scalacheck.Arbitrary[$tpe]",
          q"_root_.pl.iterators.kebs.scalacheck.internal.LocalArbitraries.level[$tpe]($recursive)"
        )
      }(None)
    })

  override protected def ownLevel(instance: LocalInstance, config: Tree): Option[Tree] = {
    import instance.tpe.Underlying as X
    Some(c.untypecheck(arbitraryLevel[X](instance.recursiveParts).tree))
  }

  def level[T: c.WeakTypeTag](recursive: c.Expr[String]): c.Expr[Arbitrary[T]] = recursive.tree match {
    case Literal(Constant(parts: String)) => retyped(arbitraryLevel[T](RecursiveParts.read(parts)))
    case other                            => c.abort(c.enclosingPosition, s"Not a literal: $other")
  }
}
