package pl.iterators.kebs.core.macros.internal

import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}

private[kebs] trait EnumSupportMacrosImpl extends EnumCasesMacrosImpl { this: hearth.MacroCommons =>

  def casesOf[E: Type]: Expr[List[E]] =
    caseObjectsOf[E].getOrElse(
      Environment.reportErrorAndAbort(s"${Type[E].plainPrint} must be an enum whose cases are all objects (no parameters)")
    )

  // the values of the companion where it has them, as an Enumeratum enum does, and the case objects otherwise
  def entriesOf[E: Type](fallback: Option[Expr[List[E]]], neither: => String): Expr[List[E]] =
    (companionValues[E], fallback) match {
      case (Some(values), Some(caseObjects)) =>
        Expr.quote {
          val fromCompanion = Expr.splice(values)
          // enumeratum's Scala 3 findValues finds nothing for an enum declared inside a class
          if (fromCompanion.nonEmpty) fromCompanion else Expr.splice(caseObjects)
        }
      case (Some(values), None)      => values
      case (None, Some(caseObjects)) => caseObjects
      case (None, None)              => Environment.reportErrorAndAbort(neither)
    }

  def noEntries[E: Type]: String =
    s"${Type[E].plainPrint} has neither a companion object with values nor cases that are all objects"

  // names are toString, as in kebs 2
  def byToString[E: Type]: Expr[E => String] = Expr.quote((e: E) => e.toString)

  def enumLikeOf[E: Type](entries: Expr[List[E]], name: Expr[E => String]): Expr[EnumLike[E]] =
    Expr.quote(EnumLike[E](Expr.splice(entries), Expr.splice(name)))

  def valueEnumLikeOf[V: Type, E <: ValueEnumLikeEntry[V]: Type](entries: Expr[List[E]]): Expr[ValueEnumLike[V, E]] =
    Expr.quote(ValueEnumLike[V, E](Expr.splice(entries)))

  private def companionValues[E: Type]: Option[Expr[List[E]]] = {
    implicit val SeqOfE: Type[Seq[E]] = Type.of[Seq[E]]
    Type.companionObject[E].flatMap { companion =>
      import companion.{Underlying as Companion, value as companionExpr}
      Type[Companion]
        .unsortedMethodsNamed("values")
        .iterator
        .filter(_.isAvailable(AtCallSite))
        .map((method: Method) => method)
        .map {
          case onInstance: Method.OnInstance =>
            onInstance.apply(companionExpr.asInstanceOf[Expr[onInstance.Instance]]) match {
              case result: Method.Result[?] =>
                import result.Returned
                if (Returned <:< Type[Seq[E]])
                  result.build().toOption.map(values => Expr.quote(Expr.splice(values.asInstanceOf[Expr[Seq[E]]]).toList))
                else None
              case _ => None
            }
          case _ => None
        }
        .collectFirst { case Some(values) => values }
    }
  }
}
