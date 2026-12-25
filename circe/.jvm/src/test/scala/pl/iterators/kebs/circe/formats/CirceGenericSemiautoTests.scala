package pl.iterators.kebs.circe.formats

import io.circe.Encoder
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirceSemiauto
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.naming.Naming
import pl.iterators.kebs.testkit.semiauto.Inner

object CirceGenericSemiautoTestDomain {
  trait Snake extends KebsCirceSemiauto {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase)
  }
  object Protocol     extends Snake
  object ImportInBody extends Snake {
    import io.circe.generic.semiauto._
    val encoder: Encoder[Inner] = deriveEncoder[Inner]
  }

  import io.circe.generic.semiauto._
  object ImportAround extends Snake {
    val encoder: Encoder[Inner] = deriveEncoder[Inner]
  }
}

// kebs' derive* methods are named as those of io.circe.generic.semiauto
class CirceGenericSemiautoTests extends AnyFunSuite with Matchers {
  import CirceGenericSemiautoTestDomain._

  private val byKebs  = """{"foo_bar":1}"""
  private val byCirce = """{"fooBar":1}"""

  test("both imported with wildcards: a call is ambiguous") {
    "{ import Protocol._; import io.circe.generic.semiauto._; deriveEncoder[Inner] }" shouldNot typeCheck
    "{ import Protocol._; import io.circe.generic.semiauto._; deriveDecoder[Inner] }" shouldNot typeCheck
    "{ import Protocol._; import io.circe.generic.semiauto._; deriveCodec[Inner] }" shouldNot typeCheck
    "{ import Protocol._; deriveEncoder[Inner]; deriveDecoder[Inner]; deriveCodec[Inner] }" should compile
    "{ import io.circe.generic.semiauto._; deriveEncoder[Inner]; deriveDecoder[Inner]; deriveCodec[Inner] }" should compile
  }

  test("both imported with wildcards: a qualified call picks one") {
    import Protocol._
    import io.circe.generic.semiauto
    import io.circe.generic.semiauto._
    Protocol.deriveEncoder[Inner].apply(Inner(1)).noSpaces shouldBe byKebs
    semiauto.deriveEncoder[Inner].apply(Inner(1)).noSpaces shouldBe byCirce
  }

  test("one renamed on import") {
    import Protocol._
    import io.circe.generic.semiauto.{deriveEncoder => circeEncoder}
    deriveEncoder[Inner].apply(Inner(1)).noSpaces shouldBe byKebs
    circeEncoder[Inner].apply(Inner(1)).noSpaces shouldBe byCirce
  }

  test("inside a protocol, kebs' own method wins over an import around it or in its body") {
    ImportAround.encoder(Inner(1)).noSpaces shouldBe byKebs
    ImportInBody.encoder(Inner(1)).noSpaces shouldBe byKebs
  }

  test("inside a protocol, an import within a method is ambiguous") {
    "object P extends Snake { def e: Encoder[Inner] = { import io.circe.generic.semiauto._; deriveEncoder[Inner] } }" shouldNot typeCheck
    "object P extends Snake { def e: Encoder[Inner] = { import io.circe.generic.semiauto; semiauto.deriveEncoder[Inner] } }" should compile
  }
}
