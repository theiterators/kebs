package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.EnumLike

import java.util.Locale

class EnumLikeLocaleTests extends AnyFunSuite with Matchers {

  // the other suites run in parallel and share the default locale: only the lookups run under another one
  private def underDefaultLocale[A](language: String)(lookups: => A): A = {
    val before = Locale.getDefault
    Locale.setDefault(Locale.forLanguageTag(language))
    try lookups
    finally Locale.setDefault(before)
  }

  private def named(name: String): EnumLike[String] = EnumLike[String](List(name), identity)

  for (language <- List("en", "tr", "lt")) {
    test(s"lowercase-only lookup under the default locale $language") {
      val found = underDefaultLocale(language) {
        List(
          named("INFO").withNameLowercaseOnlyOption("info"),
          named("\u00cdS").withNameLowercaseOnlyOption("\u00eds"),
          named("\u0130X").withNameLowercaseOnlyOption("i\u0307x"),
          named("\u039f\u03a3").withNameLowercaseOnlyOption("\u03bf\u03c2")
        )
      }
      found shouldBe List(Some("INFO"), Some("\u00cdS"), Some("\u0130X"), Some("\u039f\u03a3"))
    }

    test(s"uppercase-only lookup under the default locale $language") {
      val found = underDefaultLocale(language) {
        List(
          named("info").withNameUppercaseOnlyOption("INFO"),
          named("i\u0307x").withNameUppercaseOnlyOption("I\u0307X"),
          named("stra\u00dfe").withNameUppercaseOnlyOption("STRASSE")
        )
      }
      found shouldBe List(Some("info"), Some("i\u0307x"), Some("stra\u00dfe"))
    }
  }
}
