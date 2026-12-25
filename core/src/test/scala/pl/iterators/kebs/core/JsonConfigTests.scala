package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.json.{JsonConfig, NoneHandling}
import pl.iterators.kebs.core.naming.Naming

class JsonConfigTests extends AnyFunSuite with Matchers {
  private def settings(config: JsonConfig): (Naming, Naming, NoneHandling, Boolean, Option[String]) =
    (config.fieldNaming, config.constructorNaming, config.noneHandling, config.useDefaults, config.discriminator)

  private val changed = JsonConfig.default
    .withFieldNaming(Naming.snakeCase)
    .withConstructorNaming(Naming.kebabCase)
    .withNoneHandling(NoneHandling.Omit)
    .withDefaults
    .withDiscriminator("type")

  test("defaults") {
    settings(JsonConfig.default) shouldBe ((Naming.identity, Naming.identity, NoneHandling.WriteNull, false, None))
  }

  test("each builder sets exactly its field") {
    val initial = settings(JsonConfig.default)
    settings(JsonConfig.default.withFieldNaming(Naming.snakeCase)) shouldBe initial.copy(_1 = Naming.snakeCase)
    settings(JsonConfig.default.withConstructorNaming(Naming.kebabCase)) shouldBe initial.copy(_2 = Naming.kebabCase)
    settings(JsonConfig.default.withNoneHandling(NoneHandling.Omit)) shouldBe initial.copy(_3 = NoneHandling.Omit)
    settings(JsonConfig.default.withDefaults) shouldBe initial.copy(_4 = true)
    settings(JsonConfig.default.withDiscriminator("type")) shouldBe initial.copy(_5 = Some("type"))
    settings(changed) shouldBe ((Naming.snakeCase, Naming.kebabCase, NoneHandling.Omit, true, Some("type")))
  }

  test("defaults and the discriminator can be taken back") {
    settings(changed.withoutDefaults) shouldBe settings(changed).copy(_4 = false)
    settings(changed.withoutDiscriminator) shouldBe settings(changed).copy(_5 = None)
  }

  test("toString shows the settings") {
    changed.toString shouldBe
    "JsonConfig(fieldNaming = Naming.snakeCase, constructorNaming = Naming.kebabCase, noneHandling = Omit, " +
    "useDefaults = true, discriminator = Some(type))"
  }
}
