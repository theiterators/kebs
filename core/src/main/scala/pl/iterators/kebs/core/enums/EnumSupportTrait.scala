package pl.iterators.kebs.core.enums

/** What the support traits of kebs 2 put in scope: `KebsEnum`, `KebsValueEnum`, `KebsEnumeratum` and `KebsValueEnumeratum`. Where one of
  * them is in scope, or in the implicit scope of an enum (a package object that extends it), kebs finds only the enums that those traits
  * cover, as kebs 2 did. Not for your code.
  */
object EnumSupportTrait {
  final class KebsEnum[-E] private[EnumSupportTrait] ()
  final class KebsValueEnum[-E] private[EnumSupportTrait] ()
  final class KebsEnumeratum[-E] private[EnumSupportTrait] ()
  final class KebsValueEnumeratum[-E] private[EnumSupportTrait] ()

  val KebsEnum: KebsEnum[Any]                       = new KebsEnum[Any]
  val KebsValueEnum: KebsValueEnum[Any]             = new KebsValueEnum[Any]
  val KebsEnumeratum: KebsEnumeratum[Any]           = new KebsEnumeratum[Any]
  val KebsValueEnumeratum: KebsValueEnumeratum[Any] = new KebsValueEnumeratum[Any]

  private[kebs] def inScope(covered: String): String =
    s"a support trait of kebs 2 (KebsEnum, KebsValueEnum, KebsEnumeratum, KebsValueEnumeratum) is in scope here. " +
      s"kebs then finds only the enums that the ones in scope cover, and $covered is none of them"
}
