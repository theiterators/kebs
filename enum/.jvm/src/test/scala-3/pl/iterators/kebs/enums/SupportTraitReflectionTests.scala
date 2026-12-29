package pl.iterators.kebs.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class SupportTraitReflectionTests extends AnyFunSuite with Matchers {
  class WithEnums      extends KebsEnum
  class WithValueEnums extends KebsValueEnum

  // the accessor the compiler makes for a macro of another package can have a type that is no class
  private def methodsOf(cls: Class[?]): Seq[String] = (cls.getMethods ++ cls.getDeclaredMethods).toSeq.map(_.getName)

  test("a class that has KebsEnum can be reflected over") {
    methodsOf(classOf[WithEnums]) should contain("kebsEnumInScope")
    methodsOf(classOf[KebsEnum]) should contain("kebsEnumInScope")
  }

  test("a class that has KebsValueEnum can be reflected over") {
    methodsOf(classOf[WithValueEnums]) should contain("kebsValueEnumInScope")
    methodsOf(classOf[KebsValueEnum]) should contain("kebsValueEnumInScope")
  }
}
