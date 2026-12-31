package pl.iterators.kebs.core.macros.internal

private[kebs] trait EnumCasesMacrosImpl { this: hearth.MacroCommons =>

  def caseObjectsOf[E: Type]: Option[Expr[List[E]]] =
    try caseObjectsOrNone[E]
    catch { case scala.util.control.NonFatal(_) => None }

  /** Whether E is sealed and all its cases are objects, also those that cannot be referred to from here. */
  def hasOnlyObjects[E: Type]: Boolean =
    casesOfSealed[E].exists(_.forall { found =>
      import found.Underlying as C
      isSingleton[C]
    })

  private def caseObjectsOrNone[E: Type]: Option[Expr[List[E]]] =
    casesOfSealed[E].filter(_.nonEmpty).flatMap { cases =>
      val objects = cases.map { found =>
        import found.Underlying as C
        Expr.singletonOf[C].map(_.upcast[E])
      }
      if (objects.forall(_.isDefined)) Some(listOf(objects.flatten)) else None
    }

  // in halves: with an operator nested for each entry, a large enum overflows the stack of the compiler
  private def listOf[E: Type](entries: List[Expr[E]]): Expr[List[E]] = entries match {
    case Nil          => Expr.quote(List.empty[E])
    case entry :: Nil => Expr.quote(Expr.splice(entry) :: List.empty[E])
    case _            =>
      val (first, second) = entries.splitAt(entries.size / 2)
      Expr.quote(Expr.splice(listOf(first)) ::: Expr.splice(listOf(second)))
  }

  // in declaration order, with the cases of a sealed case in its place; a case of two sealed parents is there once
  private def casesOfSealed[E: Type]: Option[List[??]] =
    allCasesOfSealed[E].map(_.foldLeft(List.empty[??]) { (kept, found) =>
      if (kept.exists(isSame(_, found))) kept else found :: kept
    }.reverse)

  private def allCasesOfSealed[E: Type]: Option[List[??]] =
    // not directChildren, which has one of two cases with the same simple name
    Type
      .directChildrenList[E]
      .map(_.flatMap { case (_, child) =>
        import child.Underlying as C
        (if (isSingleton[C]) None else allCasesOfSealed[C]).getOrElse(List(Type[C].as_??))
      })

  private def isSingleton[C: Type]: Boolean = Type.isObject[C] || Type.isVal[C]

  private def isSame(one: ??, other: ??): Boolean = {
    import one.Underlying as A
    import other.Underlying as B
    Type.isSameAs[A, B]
  }
}
