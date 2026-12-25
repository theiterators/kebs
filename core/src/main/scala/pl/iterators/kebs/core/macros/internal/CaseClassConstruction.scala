package pl.iterators.kebs.core.macros.internal

import hearth.MacroCommons
import hearth.fp.effect.MIO
import hearth.fp.instances.*

// How value classes and derived case classes are built. Never through Mirror.fromProduct: it gets around a constructor that is
// not accessible here, and the Scala team rules that a leak (scala/scala3#27649).
private[core] trait CaseClassConstruction { this: MacroCommons =>

  // Scala 3 compiles `new` of an abstract class in a macro's result, and it fails when it runs
  protected def viaConstructor[T: Type](caseClass: CaseClass[T], fields: List[(String, Expr_??)]): Option[Expr[T]] =
    if (Type.isAbstract[T]) None
    else {
      val byName = fields.toMap
      caseClass.construct[MIO](param => MIO.pure(byName(param.name))).unsafe.runSync._2 match {
        case Right(Some(constructed)) => Some(constructed)
        case _                        => None
      }
    }

  // The apply with the types of the fields in their order: any other is an overload next to the synthetic one, which hearth
  // does not list on Scala 3. Its parameters may have names of their own, but one named after a field takes that field.
  protected def viaCompanionApply[T: Type](fields: List[(String, Expr_??)]): Option[Expr[T]] = {
    val byName  = fields.toMap
    val inOrder = fields.map(_._2)
    viaApply[T] { params =>
      if (!accept(params, inOrder, exactly = true)) None
      else {
        val others = fields.collect { case (name, field) if !params.exists(_._1 == name) => field }.iterator
        val named  = params.map { case (name, _) => byName.getOrElse(name, others.next()) }
        Some(if (accept(params, named, exactly = true)) named else inOrder)
      }
    }
  }

  protected def viaOverloadedApply[T: Type](fields: List[(String, Expr_??)]): Option[Expr[T]] = {
    val byName                                      = fields.toMap
    def overload(exactly: Boolean): Option[Expr[T]] = viaApply[T] { params =>
      val named = params.flatMap { case (name, _) => byName.get(name) }
      if (named.size == fields.size && accept(params, named, exactly)) Some(named) else None
    }
    overload(exactly = true).orElse(overload(exactly = false))
  }

  protected def rejectUnbuildable[T: Type](instance: String): Nothing = Environment.reportErrorAndAbort(
    s"${Type[T].plainPrint} cannot be built here: neither its constructor nor an apply of its companion that takes its fields is accessible. Give the companion a public apply (it may validate), or define an implicit $instance"
  )

  // exactly: at the types of the arguments, not at wider ones
  private def accept(params: List[(String, Parameter)], arguments: List[Expr_??], exactly: Boolean): Boolean =
    params.size == arguments.size && params.zip(arguments).forall { case ((_, param), argument) =>
      if (exactly) argument.Underlying =:= param.tpe.Underlying else argument.Underlying <:< param.tpe.Underlying
    }

  private def viaApply[T: Type](argumentsOf: List[(String, Parameter)] => Option[List[Expr_??]]): Option[Expr[T]] = {
    def built(method: Method): Option[Expr[T]] = method match {
      case result: Method.Result[?] =>
        import result.Returned
        if (Returned <:< Type[T]) result.build().toOption.map(_.asInstanceOf[Expr[T]]) else None
      case _ => None
    }
    def walk(method: Method): Option[Expr[T]] = method match {
      case types: Method.ApplyTypes =>
        val typeParams = types.typeParams.flatten
        val typeArgs   = Type.typeArguments[T]
        if (typeParams.size == typeArgs.size) walk(types.apply(typeParams.zip(typeArgs).toMap)) else None
      case values: Method.ApplyValues =>
        val params = values.parameters.flatMap(_.toList)
        argumentsOf(params).flatMap(arguments => built(values.apply(params.map(_._1).zip(arguments).toMap)))
      case _ => argumentsOf(Nil).flatMap(_ => built(method))
    }
    Type[T].unsortedMethodsNamed("apply").iterator.filter(_.isAvailable(AtCallSite)).map(walk).collectFirst { case Some(e) => e }
  }
}
