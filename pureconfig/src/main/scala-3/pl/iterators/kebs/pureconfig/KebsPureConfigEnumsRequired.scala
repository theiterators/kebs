package pl.iterators.kebs.pureconfig

import pl.iterators.kebs.core.enums.{EnumLike, IsValueEnum}
import pl.iterators.kebs.pureconfig.internal.EnumsRequired
import pureconfig.{ConfigReader, ConfigWriter}

import scala.annotation.compileTimeOnly
import scala.quoted.*

private[pureconfig] trait KebsPureConfigValueEnumsRequired {
  transparent inline implicit def kebsValueEnumReaderRequired[E](using IsValueEnum[E]): ConfigReader[E] =
    ${ KebsPureConfigMacros.valueEnumReaderRequired[E] }
  transparent inline implicit def kebsValueEnumWriterRequired[E](using IsValueEnum[E]): ConfigWriter[E] =
    ${ KebsPureConfigMacros.valueEnumWriterRequired[E] }
}

// Without a reader of its own an enum is left to PureConfig's derivation, which reads it as a sealed hierarchy. So an
// enum that has no instance anywhere else gets one here that does not compile. It comes before the one of value enums,
// so an entry with a name and a value is an enum here.
private[pureconfig] trait KebsPureConfigEnumsRequired extends KebsPureConfigValueEnumsRequired {
  // DummyImplicit: an export makes these siblings of enumReader and enumWriter, and the compiler takes two givens of one
  // owner and one signature for one candidate when it checks for divergence: the search here would not find enumReader
  transparent inline implicit def kebsEnumReaderRequired[E](using EnumLike[E], DummyImplicit): ConfigReader[E] =
    ${ KebsPureConfigMacros.enumReaderRequired[E] }
  transparent inline implicit def kebsEnumWriterRequired[E](using EnumLike[E], DummyImplicit): ConfigWriter[E] =
    ${ KebsPureConfigMacros.enumWriterRequired[E] }
}

private[pureconfig] object KebsPureConfigMacros {
  def enumReaderRequired[E: Type](using Quotes): Expr[ConfigReader[E]] =
    unlessElsewhere[ConfigReader[E]](EnumsRequired.noEnumReader(Type.show[E]))
  def enumWriterRequired[E: Type](using Quotes): Expr[ConfigWriter[E]] =
    unlessElsewhere[ConfigWriter[E]](EnumsRequired.noEnumWriter(Type.show[E]))
  def valueEnumReaderRequired[E: Type](using Quotes): Expr[ConfigReader[E]] =
    unlessElsewhere[ConfigReader[E]](EnumsRequired.noValueEnumReader(Type.show[E]))
  def valueEnumWriterRequired[E: Type](using Quotes): Expr[ConfigWriter[E]] =
    unlessElsewhere[ConfigWriter[E]](EnumsRequired.noValueEnumWriter(Type.show[E]))

  // An expansion that fails is a candidate that did not apply: the search that asked goes on to the other instance. Without
  // one, an error reported here would be the same to that search, and PureConfig would derive the enum. So the expansion is
  // code that does not compile: a reference to a definition that says why.
  private def unlessElsewhere[I: Type](message: String)(using q: Quotes): Expr[I] = {
    import q.reflect.*
    if (EnumsRequired.isSearching) report.errorAndAbort("Not an instance")
    EnumsRequired.searching(Implicits.search(TypeRepr.of[I])) match {
      case _: ImplicitSearchSuccess      => report.errorAndAbort(s"${Type.show[I]} has an instance elsewhere")
      case ambiguous: AmbiguousImplicits => report.errorAndAbort(ambiguous.explanation)
      case _                             =>
        '{
          @compileTimeOnly(${ Expr(message) }) def kebsNoInstance: I = throw new IllegalStateException("No instance")
          ${ atExpansion('{ kebsNoInstance }) }
        }
    }
  }

  // The reference of a quote has the position of the quote, and the compiler hides an error where it has reported one: of
  // the enums of a file it would show the first. A tree that is made here has the position of the expansion.
  private def atExpansion[I: Type](reference: Expr[I])(using q: Quotes): Expr[I] = {
    import q.reflect.*
    Ref(reference.asTerm.underlyingArgument.symbol).asExprOf[I]
  }
}
