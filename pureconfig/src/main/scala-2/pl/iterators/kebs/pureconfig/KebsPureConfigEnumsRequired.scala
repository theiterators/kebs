package pl.iterators.kebs.pureconfig

import pl.iterators.kebs.core.enums.{EnumLike, IsValueEnum}
import pl.iterators.kebs.pureconfig.internal.EnumsRequired
import pureconfig.{ConfigReader, ConfigWriter, ExportedReaders, ExportedWriters}

import scala.language.experimental.macros
import scala.reflect.macros.{whitebox, TypecheckException}

private[pureconfig] trait KebsPureConfigValueEnumsRequired {
  implicit def kebsValueEnumReaderRequired[E](implicit ev: IsValueEnum[E]): ConfigReader[E] =
    macro KebsPureConfigMacros.valueEnumReaderRequired[E]
  implicit def kebsValueEnumWriterRequired[E](implicit ev: IsValueEnum[E]): ConfigWriter[E] =
    macro KebsPureConfigMacros.valueEnumWriterRequired[E]
}

// Without a reader of its own an enum is left to PureConfig's derivation, which reads it as a sealed hierarchy. So an
// enum that has no instance anywhere else gets one here that does not compile. It comes before the one of value enums,
// so an entry with a name and a value is an enum here.
private[pureconfig] trait KebsPureConfigEnumsRequired extends KebsPureConfigValueEnumsRequired {
  implicit def kebsEnumReaderRequired[E](implicit ev: EnumLike[E]): ConfigReader[E] =
    macro KebsPureConfigMacros.enumReaderRequired[E]
  implicit def kebsEnumWriterRequired[E](implicit ev: EnumLike[E]): ConfigWriter[E] =
    macro KebsPureConfigMacros.enumWriterRequired[E]
}

// whitebox: a blackbox macro is expanded after the search has chosen it, when failing is an error and no way to step aside
final private[pureconfig] class KebsPureConfigMacros(val c: whitebox.Context) {
  import c.universe._

  def enumReaderRequired[E: c.WeakTypeTag](ev: c.Tree): c.Tree =
    unlessElsewhere(typeOf[ConfigReader[Any]], weakTypeOf[E], EnumsRequired.noEnumReader)
  def enumWriterRequired[E: c.WeakTypeTag](ev: c.Tree): c.Tree =
    unlessElsewhere(typeOf[ConfigWriter[Any]], weakTypeOf[E], EnumsRequired.noEnumWriter)
  def valueEnumReaderRequired[E: c.WeakTypeTag](ev: c.Tree): c.Tree =
    unlessElsewhere(typeOf[ConfigReader[Any]], weakTypeOf[E], EnumsRequired.noValueEnumReader)
  def valueEnumWriterRequired[E: c.WeakTypeTag](ev: c.Tree): c.Tree =
    unlessElsewhere(typeOf[ConfigWriter[Any]], weakTypeOf[E], EnumsRequired.noValueEnumWriter)

  // exportedReader and exportedWriter are how pureconfig.generic.auto derives, which is what an enum is not left to
  private val notInstances =
    List("kebsEnumReaderRequired", "kebsEnumWriterRequired", "kebsValueEnumReaderRequired", "kebsValueEnumWriterRequired")
      .map(name => typeOf[KebsPureConfigEnumsRequired].member(TermName(name))) ++
      List(typeOf[ExportedReaders].member(TermName("exportedReader")), typeOf[ExportedWriters].member(TermName("exportedWriter")))

  // An expansion that fails is a candidate that did not apply: the search that asked goes on to the other instance. Without
  // one, an error reported here would be the same to that search, and PureConfig would derive the enum. So the expansion is
  // code that does not compile: a reference to a definition that says why, which refers to the placeholder for where a
  // macro types the code again and the annotation of the definition is lost.
  private def unlessElsewhere(typeClass: Type, entry: Type, message: String => String): Tree = {
    if (EnumsRequired.isSearching) c.abort(c.enclosingPosition, "Not an instance")
    val wanted    = appliedType(typeClass.typeConstructor, entry)
    val elsewhere = EnumsRequired.searching {
      try c.inferImplicitValueIgnoring(wanted, silent = true)(notInstances*).nonEmpty
      catch {
        case error: TypecheckException if error.getMessage.startsWith("ambiguous implicit values:") => true
        case _: TypecheckException                                                                  => false
      }
    }
    if (elsewhere) c.abort(c.enclosingPosition, s"$wanted has an instance elsewhere")
    else
      q"""{
        @_root_.scala.annotation.compileTimeOnly(${message(entry.toString)}) def kebsNoInstance: $wanted =
          _root_.pl.iterators.kebs.pureconfig.internal.PureConfigPlaceholder.noEnumInstance[$wanted]
        kebsNoInstance
      }"""
  }
}
