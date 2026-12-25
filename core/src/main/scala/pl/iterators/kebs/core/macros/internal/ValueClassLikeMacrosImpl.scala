package pl.iterators.kebs.core.macros.internal

import pl.iterators.kebs.core.macros.ValueClassLike

private[kebs] trait ValueClassLikeMacrosImpl extends CaseClassConstruction { this: hearth.MacroCommons =>

  // Scala 3: a private field is read with productElement, as kebs 2 did there; on Scala 2 it has no instance, as in kebs 2
  protected def readsPrivateField: Boolean = false

  def checkValueClass[T: Type]: Unit = {
    singleFieldOrAbort[T]
    ()
  }

  def deriveValueClassLike[T: Type]: Expr_?? = {
    val (caseClass, field) = singleFieldOrAbort[T]
    // a nested path (field.tpe.Underlying) breaks cross-quotes on 2.13
    val fieldType: ?? = field.tpe
    import fieldType.Underlying as F
    implicit val ValueClassLikeType: Type[ValueClassLike[T, F]] = Type.of[ValueClassLike[T, F]]
    build[T, F](caseClass, field.name).as_??
  }

  private def singleFieldOrAbort[T: Type]: (CaseClass[T], Parameter) = {
    val caseClass: CaseClass[T] = CaseClass.parse[T].toOption match {
      case Some(cc) => cc
      case None     => Environment.reportErrorAndAbort(s"${Type[T].prettyPrint} is not a case class")
    }
    val field: Parameter = singleField(caseClass).getOrElse(
      Environment.reportErrorAndAbort(s"To derive ValueClassLike, ${Type[T].prettyPrint} must have exactly one field")
    )
    (caseClass, field)
  }

  private def singleField[T](caseClass: CaseClass[T]): Option[Parameter] =
    caseClass.primaryConstructor.parameters.flatMap(_.values.toList) match {
      case single :: Nil => Some(single)
      case _             => None
    }

  private def build[T: Type, F: Type](caseClass: CaseClass[T], field: String): Expr[ValueClassLike[T, F]] = {
    // companion apply first, so that validating/normalising applys are honoured
    def construct(arg: Expr[F]): Expr[T] = {
      val fields = List(field -> arg.as_??)
      viaCompanionApply[T](fields)
        .orElse(viaConstructor[T](caseClass, fields))
        .getOrElse(
          Environment.reportErrorAndAbort(
            s"${Type[T].prettyPrint} has neither an apply nor a constructor accessible here, and kebs does not build it through Mirror.fromProduct: give it a public apply (it may validate) or a ValueClassLike in its companion"
          )
        )
    }

    def access(value: Expr[T]): Expr[F] =
      caseClass.caseFieldValuesAt(value).headOption match {
        case Some((_, fieldValue)) =>
          import fieldValue.{Underlying as G, value as extracted}
          extracted.asInstanceOf[Expr[F]]
        case None if readsPrivateField =>
          Expr.quote(Expr.splice(value).asInstanceOf[Product].productElement(0).asInstanceOf[F])
        case None => Environment.reportErrorAndAbort(s"The field of ${Type[T].prettyPrint} is not accessible")
      }

    Expr.quote {
      new ValueClassLike[T, F](
        (f: F) => Expr.splice(construct(Expr.quote(f))),
        (t: T) => Expr.splice(access(Expr.quote(t)))
      )
    }
  }
}
