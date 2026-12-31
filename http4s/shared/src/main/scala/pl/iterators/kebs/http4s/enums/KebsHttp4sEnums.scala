package pl.iterators.kebs.http4s.enums

import org.http4s.QueryParamDecoder
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.http4s.QueryParamFailure

trait KebsHttp4sEnums extends _root_.pl.iterators.kebs.core.enums.KebsQueryEnumNaming {
  def namedEnumQueryParamDecoder[E](naming: EnumNaming)(implicit `enum`: EnumLike[E]): QueryParamDecoder[E] = {
    val named = naming.applyTo(`enum`)
    QueryParamDecoder[String].emap(str => naming.lookup(named, str).toRight(QueryParamFailure(named.unknownNameMessage(str))))
  }
  implicit def enumQueryParamDecoder[E](implicit e: EnumLike[E]): QueryParamDecoder[E] = namedEnumQueryParamDecoder[E](kebsQueryEnumNaming)
}

trait KebsHttp4sValueEnums {
  implicit def valueEnumQueryParamDecoder[V, E <: ValueEnumLikeEntry[V]](implicit
      e: ValueEnumLike[V, E],
      qpd: QueryParamDecoder[V]
  ): QueryParamDecoder[E] = qpd.emap(value => e.withValueOption(value).toRight(QueryParamFailure(e.unknownValueMessage(value))))
}
