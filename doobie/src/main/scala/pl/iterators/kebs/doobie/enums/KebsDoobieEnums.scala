package pl.iterators.kebs.doobie.enums

import cats.Show
import org.tpolecat.typename.TypeName
import org.typelevel.doobie.Meta
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.doobie.KebsDoobie

import scala.reflect.ClassTag

trait KebsDoobieEnumsBase {
  protected def namedEnumMeta[E](e: EnumLike[E], naming: EnumNaming)(implicit m: Meta[String], name: TypeName[E]): Meta[E] = {
    val named = naming.applyTo(e)
    m.tiemap(entry(named, naming))(named.getName)
  }

  protected def namedEnumArrayMeta[E](e: EnumLike[E], naming: EnumNaming)(implicit
      m: Meta[Array[String]],
      cte: ClassTag[E],
      name: TypeName[Array[E]]
  ): Meta[Array[E]] = {
    implicit val show: Show[Array[String]] = KebsDoobie.showArray
    val named                              = naming.applyTo(e)
    m.tiemap(KebsDoobie.each(entry(named, naming)))(_.map(named.getName))
  }

  protected def namedEnumOptionArrayMeta[E](e: EnumLike[E], naming: EnumNaming)(implicit
      m: Meta[Array[Option[String]]],
      cte: ClassTag[Option[E]],
      name: TypeName[Array[Option[E]]]
  ): Meta[Array[Option[E]]] = {
    implicit val show: Show[Array[Option[String]]] = KebsDoobie.showArray
    val named                                      = naming.applyTo(e)
    m.tiemap(KebsDoobie.each(KebsDoobie.option(entry(named, naming))))(_.map(_.map(named.getName)))
  }

  private def entry[E](named: EnumLike[E], naming: EnumNaming): String => Either[String, E] =
    name => naming.lookup(named, name).toRight(s"$name should be one of ${named.names.mkString(", ")}")
}

trait KebsDoobieEnums extends KebsDoobieEnumsBase {
  // mixing the base trait with one of its presets must not compile (it would silently pick one of them)
  protected def kebsDoobieEnums: Unit = ()

  implicit def enumMeta[E](implicit e: EnumLike[E], naming: EnumNaming, m: Meta[String], name: TypeName[E]): Meta[E] =
    namedEnumMeta(e, naming)
  implicit def enumArrayMeta[E](implicit
      e: EnumLike[E],
      naming: EnumNaming,
      m: Meta[Array[String]],
      cte: ClassTag[E],
      name: TypeName[Array[E]]
  ): Meta[Array[E]] =
    namedEnumArrayMeta(e, naming)
  implicit def enumOptionArrayMeta[E](implicit
      e: EnumLike[E],
      naming: EnumNaming,
      m: Meta[Array[Option[String]]],
      cte: ClassTag[Option[E]],
      name: TypeName[Array[Option[E]]]
  ): Meta[Array[Option[E]]] =
    namedEnumOptionArrayMeta(e, naming)
}

trait KebsDoobieEnumsUppercase extends KebsDoobieEnumsBase {
  protected def kebsDoobieEnums: Unit = ()

  implicit def enumMeta[E](implicit e: EnumLike[E], m: Meta[String], name: TypeName[E]): Meta[E] =
    namedEnumMeta(e, EnumNaming.uppercase)
  implicit def enumArrayMeta[E](implicit
      e: EnumLike[E],
      m: Meta[Array[String]],
      cte: ClassTag[E],
      name: TypeName[Array[E]]
  ): Meta[Array[E]] =
    namedEnumArrayMeta(e, EnumNaming.uppercase)
  implicit def enumOptionArrayMeta[E](implicit
      e: EnumLike[E],
      m: Meta[Array[Option[String]]],
      cte: ClassTag[Option[E]],
      name: TypeName[Array[Option[E]]]
  ): Meta[Array[Option[E]]] =
    namedEnumOptionArrayMeta(e, EnumNaming.uppercase)
}

trait KebsDoobieEnumsLowercase extends KebsDoobieEnumsBase {
  protected def kebsDoobieEnums: Unit = ()

  implicit def enumMeta[E](implicit e: EnumLike[E], m: Meta[String], name: TypeName[E]): Meta[E] =
    namedEnumMeta(e, EnumNaming.lowercase)
  implicit def enumArrayMeta[E](implicit
      e: EnumLike[E],
      m: Meta[Array[String]],
      cte: ClassTag[E],
      name: TypeName[Array[E]]
  ): Meta[Array[E]] =
    namedEnumArrayMeta(e, EnumNaming.lowercase)
  implicit def enumOptionArrayMeta[E](implicit
      e: EnumLike[E],
      m: Meta[Array[Option[String]]],
      cte: ClassTag[Option[E]],
      name: TypeName[Array[Option[E]]]
  ): Meta[Array[Option[E]]] =
    namedEnumOptionArrayMeta(e, EnumNaming.lowercase)
}

trait KebsDoobieValueEnums {
  implicit def valueEnumMeta[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E], m: Meta[V], name: TypeName[E]): Meta[E] = {
    implicit val show: Show[V] = Show.fromToString
    m.tiemap(entry(e))(_.value)
  }

  implicit def valueEnumArrayMeta[V, E <: ValueEnumLikeEntry[V]](implicit
      e: ValueEnumLike[V, E],
      m: Meta[Array[V]],
      cte: ClassTag[E],
      ctv: ClassTag[V],
      name: TypeName[Array[E]]
  ): Meta[Array[E]] = {
    implicit val show: Show[Array[V]] = KebsDoobie.showArray
    m.tiemap(KebsDoobie.each(entry(e)))(_.map(_.value))
  }

  implicit def valueEnumOptionArrayMeta[V, E <: ValueEnumLikeEntry[V]](implicit
      e: ValueEnumLike[V, E],
      m: Meta[Array[Option[V]]],
      cte: ClassTag[Option[E]],
      ctv: ClassTag[V],
      name: TypeName[Array[Option[E]]]
  ): Meta[Array[Option[E]]] = {
    implicit val show: Show[Array[Option[V]]] = KebsDoobie.showArray
    m.tiemap(KebsDoobie.each(KebsDoobie.option(entry(e))))(_.map(_.map(_.value)))
  }

  private def entry[V, E <: ValueEnumLikeEntry[V]](e: ValueEnumLike[V, E]): V => Either[String, E] =
    value => e.withValueOption(value).toRight(s"$value should be one of ${e.values.map(_.value).mkString(", ")}")
}
