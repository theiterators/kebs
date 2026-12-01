package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

import java.util.concurrent.atomic.AtomicInteger

object SprayWriteTestDomain {
  object Protocol extends DefaultJsonProtocol with KebsSprayJson

  // asked whether it equals None, a BigDecimal like 9.99 throws and catches an exception
  final class Compared(val n: Int) {
    override def equals(other: Any): Boolean = {
      Compared.calls.incrementAndGet()
      super.equals(other)
    }
    override def hashCode: Int = n
  }
  object Compared {
    val calls                                 = new AtomicInteger
    implicit val format: JsonFormat[Compared] = new JsonFormat[Compared] {
      def write(compared: Compared): JsValue = JsNumber(compared.n)
      def read(json: JsValue): Compared      = new Compared(DefaultJsonProtocol.IntJsonFormat.read(json))
    }
  }

  final case class Holder(compared: Compared, price: BigDecimal)
}

class SprayWriteTests extends AnyFunSuite with Matchers {
  import SprayWriteTestDomain._
  import Protocol._

  test("writing a field does not compare its value") {
    val format = implicitly[RootJsonFormat[Holder]]
    val before = Compared.calls.get
    format.write(Holder(new Compared(1), BigDecimal("9.99"))) shouldBe
    JsObject("compared" -> JsNumber(1), "price" -> JsNumber(BigDecimal("9.99")))
    Compared.calls.get shouldBe before
  }
}
