package pl.iterators.kebs.slick

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, KebsDatabaseEnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.slick.hstore.KebsHStoreColumnExtensionMethods
import slick.ast.{BaseTypedType, NumericTypedType}
import slick.jdbc.{JdbcProfile, JdbcType}
import slick.lifted._

import scala.annotation.unused
import scala.reflect.ClassTag

trait KebsColumnExtensionMethods {
  implicit def stringValueColumnExt[CC](rep: Rep[CC])(implicit @unused ev: ValueClassLike[CC, String]): StringColumnExtensionMethods[CC] =
    new StringColumnExtensionMethods[CC](rep)
  implicit def stringValueOptionColumnExt[CC](rep: Rep[Option[CC]])(implicit
      @unused ev: ValueClassLike[CC, String]
  ): StringColumnExtensionMethods[Option[CC]] = new StringColumnExtensionMethods[Option[CC]](rep)
  implicit def numericValueColumnExt[CC, B](rep: Rep[CC])(implicit
      @unused ev1: ValueClassLike[CC, B],
      @unused ev2: BaseTypedType[B] with NumericTypedType
  ): BaseNumericColumnExtensionMethods[CC] = new BaseNumericColumnExtensionMethods[CC](rep)
  implicit def numericValueOptionColumnExt[CC, B](rep: Rep[Option[CC]])(implicit
      @unused ev1: ValueClassLike[CC, B],
      @unused ev2: BaseTypedType[B] with NumericTypedType
  ): OptionNumericColumnExtensionMethods[CC] =
    new OptionNumericColumnExtensionMethods[CC](rep)
  implicit def booleanValueColumnExt[CC](rep: Rep[CC])(implicit
      @unused ev: ValueClassLike[CC, Boolean]
  ): BooleanColumnExtensionMethods[CC] =
    new BooleanColumnExtensionMethods[CC](rep)
  implicit def booleanValueOptionColumnExt[CC](rep: Rep[Option[CC]])(implicit
      @unused ev: ValueClassLike[CC, Boolean]
  ): BooleanColumnExtensionMethods[Option[CC]] =
    new BooleanColumnExtensionMethods[Option[CC]](rep)

  implicit def hstoreColumnExt[KEY, VALUE](c: Rep[Map[KEY, VALUE]])(implicit
      valueType: JdbcType[VALUE],
      mapType: JdbcType[Map[KEY, VALUE]]
  ): KebsHStoreColumnExtensionMethods[KEY, VALUE, Map[KEY, VALUE]] =
    new KebsHStoreColumnExtensionMethods[KEY, VALUE, Map[KEY, VALUE]](c)

  implicit def getCCOptionMapper2TT_1[B1, B2: BaseTypedType, BR, CC](implicit
      @unused ev: ValueClassLike[CC, B1]
  ): OptionMapper2[B1, B2, BR, CC, B2, BR] =
    OptionMapper2.plain.asInstanceOf[OptionMapper2[B1, B2, BR, CC, B2, BR]]
  implicit def getCCOptionMapper2TT_2[B1, B2, BR, CC](implicit
      @unused ev: ValueClassLike[CC, B2]
  ): OptionMapper2[CC, CC, BR, CC, B2, BR] =
    OptionMapper2.plain.asInstanceOf[OptionMapper2[CC, CC, BR, CC, B2, BR]]
  implicit def getCCOptionMapper2TO[B1, B2: BaseTypedType, BR, CC](implicit
      @unused ev: ValueClassLike[CC, B1]
  ): OptionMapper2[B1, B2, BR, CC, Option[B2], Option[BR]] =
    OptionMapper2.option.asInstanceOf[OptionMapper2[B1, B2, BR, CC, Option[B2], Option[BR]]]
  implicit def getCCOptionMapper2OT[B1, B2: BaseTypedType, BR, CC](implicit
      @unused ev: ValueClassLike[CC, B1]
  ): OptionMapper2[B1, B2, BR, Option[CC], B2, Option[BR]] =
    OptionMapper2.option.asInstanceOf[OptionMapper2[B1, B2, BR, Option[CC], B2, Option[BR]]]
  implicit def getCCOptionMapper2OO[B1, B2: BaseTypedType, BR, CC](implicit
      @unused ev: ValueClassLike[CC, B1]
  ): OptionMapper2[B1, B2, BR, Option[CC], Option[B2], Option[BR]] =
    OptionMapper2.option.asInstanceOf[OptionMapper2[B1, B2, BR, Option[CC], Option[B2], Option[BR]]]
}

trait KebsSlickSupport { this: JdbcProfile =>
  trait ToFromStringForHstore[T] {
    def to(value: T): String
    def from(value: String): T
  }

  private def toFromString[T](print: T => String, parse: String => T): ToFromStringForHstore[T] =
    new ToFromStringForHstore[T] {
      override def to(value: T): String   = print(value)
      override def from(value: String): T = parse(value)
    }

  trait KebsBasicImplicits extends KebsColumnExtensionMethods {
    implicit def hstoreColumnType[A, B](implicit
        k: ToFromStringForHstore[A],
        v: ToFromStringForHstore[B],
        bct: BaseColumnType[Map[String, String]]
    ): BaseColumnType[Map[A, B]] =
      MappedColumnType.base[Map[A, B], Map[String, String]](
        _.map { case (a, b) => (k.to(a), v.to(b)) },
        _.map { case (a, b) => (k.from(a), v.from(b)) }
      )

    implicit val intToFromStringForHstore: ToFromStringForHstore[Int]         = toFromString(_.toString, _.toInt)
    implicit val longToFromStringForHstore: ToFromStringForHstore[Long]       = toFromString(_.toString, _.toLong)
    implicit val booleanToFromStringForHstore: ToFromStringForHstore[Boolean] = toFromString(_.toString, _.toBoolean)
    implicit val stringToFromStringForHstore: ToFromStringForHstore[String]   = toFromString(identity, identity)
    implicit val doubleToFromStringForHstore: ToFromStringForHstore[Double]   = toFromString(_.toString, _.toDouble)
    implicit val floatToFromStringForHstore: ToFromStringForHstore[Float]     = toFromString(_.toString, _.toFloat)
    implicit val shortToFromStringForHstore: ToFromStringForHstore[Short]     = toFromString(_.toString, _.toShort)
    implicit val byteToFromStringForHstore: ToFromStringForHstore[Byte]       = toFromString(_.toString, _.toByte)
    implicit val charToFromStringForHstore: ToFromStringForHstore[Char]       =
      toFromString(_.toString, _.headOption.getOrElse(throw new IllegalArgumentException("an empty string is not a Char")))
    implicit val bigDecimalToFromStringForHstore: ToFromStringForHstore[BigDecimal] = toFromString(_.toString, BigDecimal(_))
    implicit val bigIntToFromStringForHstore: ToFromStringForHstore[BigInt]         = toFromString(_.toString, BigInt(_))
  }

  trait KebsValueClassLikeImplicits {
    implicit def valueClassLikeColumnType[CC, B](implicit
        rep1: ValueClassLike[CC, B],
        bct: BaseColumnType[B],
        cls: ClassTag[CC]
    ): BaseColumnType[CC] =
      MappedColumnType.base[CC, B](rep1.unapply, rep1.apply)

    implicit def listValueClassLikeColumnType[CC, B](implicit
        rep1: ValueClassLike[CC, B],
        bct: BaseColumnType[List[B]]
    ): BaseColumnType[List[CC]] =
      MappedColumnType.base[List[CC], List[B]](_.map(rep1.unapply), _.map(rep1.apply))

    implicit def valueClassLikeToFromStringForHstore[CC, B](implicit
        rep: ValueClassLike[CC, B],
        toFromStringForHstore: ToFromStringForHstore[B]
    ): ToFromStringForHstore[CC] =
      toFromString(cc => toFromStringForHstore.to(rep.unapply(cc)), value => rep.apply(toFromStringForHstore.from(value)))
  }

  trait KebsInstanceConverterImplicits {
    implicit def instanceConverterColumnType[CC, B](implicit
        ico: InstanceConverter[CC, B],
        bct: BaseColumnType[B],
        cls: ClassTag[CC]
    ): BaseColumnType[CC] =
      MappedColumnType.base[CC, B](ico.encode, ico.decode)

    implicit def listInstanceConverterColumnType[CC, B](implicit
        ico: InstanceConverter[CC, B],
        bct: BaseColumnType[List[B]]
    ): BaseColumnType[List[CC]] =
      MappedColumnType.base[List[CC], List[B]](_.map(ico.encode), _.map(ico.decode))

    implicit def instanceConverterToFromStringForHstore[CC, B](implicit
        ico: InstanceConverter[CC, B],
        toFromStringForHstore: ToFromStringForHstore[B]
    ): ToFromStringForHstore[CC] =
      toFromString(cc => toFromStringForHstore.to(ico.encode(cc)), value => ico.decode(toFromStringForHstore.from(value)))
  }

  // value classes and types with a converter; enums come with KebsSlickEnums and KebsSlickValueEnums
  trait KebsSlick extends KebsBasicImplicits with KebsValueClassLikeImplicits with KebsInstanceConverterImplicits

  /** Opt-in, as in Scala 3 these break inference of slick-pg array extension methods (e.g. `@>`) on List columns. */
  trait KebsSeqImplicits {
    implicit def seqValueClassLikeColumnType[CC, B](implicit
        rep1: ValueClassLike[CC, B],
        bct: BaseColumnType[List[B]]
    ): BaseColumnType[Seq[CC]] =
      MappedColumnType.base[Seq[CC], List[B]](_.map(rep1.unapply).toList, _.map(rep1.apply))

    implicit def seqInstanceConverterColumnType[CC, B](implicit
        ico: InstanceConverter[CC, B],
        bct: BaseColumnType[List[B]]
    ): BaseColumnType[Seq[CC]] =
      MappedColumnType.base[Seq[CC], List[B]](_.map(ico.encode).toList, _.map(ico.decode))
  }

  protected trait SlickEnum extends KebsDatabaseEnumNaming {
    def namedEnumColumn[E](
        naming: EnumNaming
    )(implicit `enum`: EnumLike[E], bct: BaseColumnType[String], cls: ClassTag[E]): BaseColumnType[E] = {
      val named = naming.applyTo(`enum`)
      MappedColumnType.base[E, String](named.getName, naming.lookupOrThrow(named, _))
    }

    def enumColumn[E](`enum`: EnumLike[E])(implicit bct: BaseColumnType[String], cls: ClassTag[E]): BaseColumnType[E] =
      namedEnumColumn(EnumNaming.default)(`enum`, bct, cls)

    @deprecated("use namedEnumColumn with EnumNaming.uppercase: the preset methods are removed in kebs 4", "3.0.0")
    def uppercaseEnumColumn[E](`enum`: EnumLike[E])(implicit bct: BaseColumnType[String], cls: ClassTag[E]): BaseColumnType[E] =
      namedEnumColumn(EnumNaming.uppercase)(`enum`, bct, cls)

    @deprecated("use namedEnumColumn with EnumNaming.lowercase: the preset methods are removed in kebs 4", "3.0.0")
    def lowercaseEnumColumn[E](`enum`: EnumLike[E])(implicit bct: BaseColumnType[String], cls: ClassTag[E]): BaseColumnType[E] =
      namedEnumColumn(EnumNaming.lowercase)(`enum`, bct, cls)

    def namedEnumListColumn[E](
        naming: EnumNaming
    )(implicit `enum`: EnumLike[E], bct: BaseColumnType[List[String]]): BaseColumnType[List[E]] = {
      val named = naming.applyTo(`enum`)
      MappedColumnType.base[List[E], List[String]](_.map(named.getName), _.map(naming.lookupOrThrow(named, _)))
    }

    def namedEnumSeqColumn[E](
        naming: EnumNaming
    )(implicit `enum`: EnumLike[E], bct: BaseColumnType[List[String]]): BaseColumnType[Seq[E]] = {
      val named = naming.applyTo(`enum`)
      MappedColumnType.base[Seq[E], List[String]](_.map(named.getName).toList, _.map(naming.lookupOrThrow(named, _)))
    }

    def namedEnumToFromStringForHstore[E](naming: EnumNaming)(implicit `enum`: EnumLike[E]): ToFromStringForHstore[E] = {
      val named = naming.applyTo(`enum`)
      toFromString(named.getName, naming.lookupOrThrow(named, _))
    }
  }

  protected trait SlickValueEnum {
    def valueEnumColumnType[V, E <: ValueEnumLikeEntry[V]](
        `enum`: ValueEnumLike[V, E]
    )(implicit bct: BaseColumnType[V], cls: ClassTag[E]): BaseColumnType[E] =
      MappedColumnType.base[E, V](_.value, `enum`.withValue)
  }

  // A Scala 3 enum with a value has an EnumLike and a ValueEnumLike. What kebs 2 stores by name must stay so: lists, and
  // everything with a casing variant. Hence their name implicits are defined in subclasses of the value ones.
  protected trait SlickValueEnumImplicits extends SlickValueEnum {
    implicit def valueEnumColumn[V, E <: ValueEnumLikeEntry[V]](implicit
        ev: ValueEnumLike[V, E],
        bct: BaseColumnType[V],
        cls: ClassTag[E]
    ): BaseColumnType[E] =
      valueEnumColumnType(ev)

    implicit def valueEnumToFromStringForHstore[V, E <: ValueEnumLikeEntry[V]](implicit
        ev: ValueEnumLike[V, E],
        tfs: ToFromStringForHstore[V]
    ): ToFromStringForHstore[E] =
      toFromString(entry => tfs.to(entry.value), value => ev.withValue(tfs.from(value)))
  }

  // Scala 3 looks for the type of the argument of slick-pg's `@>` as some `T >: List[E]`, which the `Seq` implicits match
  // too. Hence the `List` ones are defined in subclasses of theirs.
  protected trait SlickValueEnumSeqImplicits {
    implicit def valueEnumSeqColumn[V, E <: ValueEnumLikeEntry[V]](implicit
        ev: ValueEnumLike[V, E],
        bct: BaseColumnType[List[V]]
    ): BaseColumnType[Seq[E]] =
      MappedColumnType.base[Seq[E], List[V]](_.map(_.value).toList, _.map(ev.withValue))
  }

  protected trait SlickValueEnumListImplicits extends SlickValueEnumSeqImplicits {
    implicit def valueEnumListColumn[V, E <: ValueEnumLikeEntry[V]](implicit
        ev: ValueEnumLike[V, E],
        bct: BaseColumnType[List[V]]
    ): BaseColumnType[List[E]] =
      MappedColumnType.base[List[E], List[V]](_.map(_.value), _.map(ev.withValue))
  }

  protected trait SlickEnumSeqImplicits extends SlickEnum with SlickValueEnumSeqImplicits {
    implicit def enumSeqColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[List[String]]): BaseColumnType[Seq[E]] =
      namedEnumSeqColumn[E](kebsDatabaseEnumNaming)
  }

  protected trait SlickEnumImplicits extends SlickEnumSeqImplicits with SlickValueEnumListImplicits {
    implicit def enumEntryColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[String], cls: ClassTag[E]): BaseColumnType[E] =
      namedEnumColumn[E](kebsDatabaseEnumNaming)

    implicit def enumListColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[List[String]]): BaseColumnType[List[E]] =
      namedEnumListColumn[E](kebsDatabaseEnumNaming)

    implicit def enumToFromStringForHstore[E](implicit ev: EnumLike[E]): ToFromStringForHstore[E] =
      namedEnumToFromStringForHstore[E](kebsDatabaseEnumNaming)
  }

  // the same implicits as SlickEnumImplicits, above the value ones for single columns too: a preset stores every enum by name
  protected trait SlickCasedEnumImplicits extends SlickEnumSeqImplicits with SlickValueEnumImplicits with SlickValueEnumListImplicits {
    implicit def enumEntryColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[String], cls: ClassTag[E]): BaseColumnType[E] =
      namedEnumColumn[E](kebsDatabaseEnumNaming)

    implicit def enumListColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[List[String]]): BaseColumnType[List[E]] =
      namedEnumListColumn[E](kebsDatabaseEnumNaming)

    implicit def enumToFromStringForHstore[E](implicit ev: EnumLike[E]): ToFromStringForHstore[E] =
      namedEnumToFromStringForHstore[E](kebsDatabaseEnumNaming)
  }

  // as with the value enums: the `List` implicits are defined in a subclass of the `Seq` ones
  protected trait SlickEnumNameSeqImplicits extends SlickEnum {
    implicit def enumSeqColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[List[String]]): BaseColumnType[Seq[E]] =
      namedEnumSeqColumn[E](kebsDatabaseEnumNaming)
  }

  /** Enums by name, as `kebsDatabaseEnumNaming` names them: columns, `List` and `Seq` columns, hstore keys and values. */
  trait KebsSlickEnums extends SlickEnumNameSeqImplicits {
    implicit def enumEntryColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[String], cls: ClassTag[E]): BaseColumnType[E] =
      namedEnumColumn[E](kebsDatabaseEnumNaming)

    implicit def enumListColumn[E](implicit ev: EnumLike[E], bct: BaseColumnType[List[String]]): BaseColumnType[List[E]] =
      namedEnumListColumn[E](kebsDatabaseEnumNaming)

    implicit def enumToFromStringForHstore[E](implicit ev: EnumLike[E]): ToFromStringForHstore[E] =
      namedEnumToFromStringForHstore[E](kebsDatabaseEnumNaming)
  }

  /** Value enums by value. Next to `KebsSlickEnums`, an entry that has a name and a value is stored by its value everywhere. */
  trait KebsSlickValueEnums extends SlickValueEnumImplicits with SlickValueEnumListImplicits

  // Neither the presets nor KebsSlickEnums mix with KebsEnumImplicits: they differ in how a Scala 3 enum with a value is
  // stored, not only in the naming.
  @deprecated(
    "mix in KebsSlickEnums and KebsSlickValueEnums. They store a Scala 3 enum with a value by its value in List and Seq columns too, see the migration guide: KebsEnumImplicits is removed in kebs 4",
    "3.0.0"
  )
  trait KebsEnumImplicits extends SlickEnumImplicits with SlickValueEnumImplicits

  @deprecated(
    "mix in KebsSlickEnums and override kebsDatabaseEnumNaming with EnumNaming.lowercase; KebsSlickValueEnums adds the value enums, and with it a Scala 3 enum with a value is stored by its value, see the migration guide: the preset traits are removed in kebs 4",
    "3.0.0"
  )
  trait KebsLowercaseEnumImplicits extends SlickCasedEnumImplicits {
    override def kebsDatabaseEnumNaming: EnumNaming = EnumNaming.lowercase
  }

  @deprecated(
    "mix in KebsSlickEnums and override kebsDatabaseEnumNaming with EnumNaming.uppercase; KebsSlickValueEnums adds the value enums, and with it a Scala 3 enum with a value is stored by its value, see the migration guide: the preset traits are removed in kebs 4",
    "3.0.0"
  )
  trait KebsUppercaseEnumImplicits extends SlickCasedEnumImplicits {
    override def kebsDatabaseEnumNaming: EnumNaming = EnumNaming.uppercase
  }
}
