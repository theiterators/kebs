package pl.iterators.kebs.doobie

import cats.effect.IO
import cats.effect.unsafe.implicits.global
import cats.syntax.apply._
import org.typelevel.doobie._
import org.typelevel.doobie.implicits._

import java.util.concurrent.atomic.AtomicInteger

// each call has a database of its own
object H2 {
  private val databases = new AtomicInteger

  private def run[A](column: String)(statements: ConnectionIO[A]): A =
    (Fragment.const(s"create table t (c $column)").update.run *> statements)
      .transact(
        Transactor.fromDriverManager[IO](
          "org.h2.Driver",
          s"jdbc:h2:mem:kebs-${databases.incrementAndGet()};DB_CLOSE_DELAY=-1",
          "sa",
          "",
          None
        )
      )
      .unsafeRunSync()

  def stored[A: Put](value: A, column: String = "varchar(32)"): String =
    run(column)(sql"insert into t values ($value)".update.run *> sql"select cast(c as varchar) from t".query[String].unique)

  def read[A: Get](literal: String, column: String = "varchar(32)"): A =
    run(column)(Fragment.const(s"insert into t values ($literal)").update.run *> sql"select c from t".query[A].unique)
}
