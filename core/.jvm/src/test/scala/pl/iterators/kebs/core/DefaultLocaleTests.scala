package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.core.naming.Naming

import java.util.Locale

// one suite: the default locale is the JVM's, and two suites that set and restore it could leave the wrong one behind
class DefaultLocaleTests extends AnyFunSuite with Matchers {
  private def underDefaultLocale[A](language: String)(body: => A): A = {
    val default = Locale.getDefault
    val display = Locale.getDefault(Locale.Category.DISPLAY)
    val format  = Locale.getDefault(Locale.Category.FORMAT)
    Locale.setDefault(Locale.forLanguageTag(language))
    try body
    finally {
      Locale.setDefault(default)
      Locale.setDefault(Locale.Category.DISPLAY, display)
      Locale.setDefault(Locale.Category.FORMAT, format)
    }
  }

  private def named(name: String): EnumLike[String] = EnumLike[String](List(name), identity)

  test("names do not depend on the default locale") {
    val names = underDefaultLocale("tr") {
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

  test("renamed enum entries are written and read the same under the default locale tr") {
    val namings =
      List(EnumNaming.uppercase, EnumNaming.lowercase, EnumNaming.snakeCase, EnumNaming.screamingSnakeCase, EnumNaming.kebabCase)
    // a Naming remembers what it renamed: a name that another suite uses too would come from there, whatever the locale
    val found = underDefaultLocale("tr") {
      "i".toUpperCase should not be "I"
      namings.map { naming =>
        val invoices = naming.applyTo(named("InvoiceItem"))
        invoices.names ++ List("INVOICE_ITEM", "invoiceitem", "INVOICEITEM", "invoice-item").flatMap(naming.lookup(invoices, _))
      }
    }
    found shouldBe List(
      List("INVOICEITEM", "InvoiceItem", "InvoiceItem"),
      List("invoiceitem", "InvoiceItem", "InvoiceItem"),
      List("invoice_item", "InvoiceItem"),
      List("INVOICE_ITEM", "InvoiceItem"),
      List("invoice-item", "InvoiceItem")
    )
  }

  test("letters change case as under an English locale") {
    val letters = (0 to Character.MAX_CODE_POINT)
      .filterNot(codePoint => codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE)
      .map(codePoint => "a" + new String(Character.toChars(codePoint)))
    letters.filter(name => Naming.lowercase(name) != name.toLowerCase(Locale.ENGLISH)) shouldBe empty
    letters.filter(name => Naming.uppercase(name) != name.toUpperCase(Locale.ENGLISH)) shouldBe empty
  }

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
