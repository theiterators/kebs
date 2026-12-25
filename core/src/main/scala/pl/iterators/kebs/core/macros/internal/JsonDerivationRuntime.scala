package pl.iterators.kebs.core.macros.internal

import pl.iterators.kebs.core.json.{JsonConfig, NoneHandling}

// what the runtimes of the JSON modules share. Called by generated code too, so its binary API is kept across 3.x
object JsonDerivationRuntime {
  final class Fields(val names: Array[String], val writeNull: Boolean, val useDefaults: Boolean)

  def value[A](values: Array[Any], index: Int): A = values(index).asInstanceOf[A]

  private[kebs] def fields(config: JsonConfig, scalaNames: List[String], renamed: List[Option[String]]): Fields =
    new Fields(fieldNames(config, scalaNames, renamed), config.noneHandling == NoneHandling.WriteNull, config.useDefaults)

  private[kebs] def fieldNames(config: JsonConfig, scalaNames: List[String], renamed: List[Option[String]]): Array[String] =
    scalaNames.zip(renamed).map { case (name, explicit) => explicit.getOrElse(config.fieldNaming(name)) }.toArray

  private[kebs] def caseIndex(tests: List[Any => Boolean], obj: Any): Int = {
    val index = tests.indexWhere(_(obj))
    if (index < 0) notACase(obj)
    index
  }

  private[kebs] def notACase(obj: Any): Nothing = throw new IllegalStateException(s"Not a case of the sealed hierarchy: $obj")

  private[kebs] def unknownCase(found: String, names: Iterable[String]): String =
    s"Unknown case '$found', expected one of: ${names.mkString(", ")}"

  // why a case cannot carry the discriminator
  private[kebs] def hasOwnField(caseName: String, field: String): String =
    s"$caseName has a field '$field' of its own, so it cannot carry the '$field' discriminator"
  private[kebs] def isNotAnObject(caseName: String, field: String): String =
    s"$caseName is not written as a JSON object, so it cannot carry the '$field' discriminator"
}
