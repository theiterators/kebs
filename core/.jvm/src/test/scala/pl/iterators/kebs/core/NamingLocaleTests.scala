package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.naming.Naming

import java.util.Locale

class NamingLocaleTests extends AnyFunSuite with Matchers {
  private def withDefaultLocale[A](locale: Locale)(body: => A): A = {
    val default = Locale.getDefault
    val display = Locale.getDefault(Locale.Category.DISPLAY)
    val format  = Locale.getDefault(Locale.Category.FORMAT)
    Locale.setDefault(locale)
    try body
    finally {
      Locale.setDefault(default)
      Locale.setDefault(Locale.Category.DISPLAY, display)
      Locale.setDefault(Locale.Category.FORMAT, format)
    }
  }

  test("names do not depend on the default locale") {
    val names = withDefaultLocale(Locale.forLanguageTag("tr")) {
      List(
        Naming.snakeCase("userId"),
        Naming.screamingSnakeCase("userId"),
        Naming.kebabCase("userId"),
        Naming.camelCase("InfoPage"),
        Naming.pascalCase("infoPage"),
        Naming.lowercase("INFO"),
        Naming.uppercase("info")
      )
    }
    names shouldBe List("user_id", "USER_ID", "user-id", "infoPage", "InfoPage", "info", "INFO")
  }

  test("letters change case as under an English locale") {
    val letters = (0 to Character.MAX_CODE_POINT)
      .filterNot(codePoint => codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE)
      .map(codePoint => "a" + new String(Character.toChars(codePoint)))
    letters.filter(name => Naming.lowercase(name) != name.toLowerCase(Locale.ENGLISH)) shouldBe empty
    letters.filter(name => Naming.uppercase(name) != name.toUpperCase(Locale.ENGLISH)) shouldBe empty
  }
}
