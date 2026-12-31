package pl.iterators.kebs.circe

class LargeEnumScala3Tests extends LargeEnumSpec {
  test("a Scala 3 enum of 300 cases compiles") {
    errors(s"enum Big { case ${entries.map(n => s"C$n").mkString(", ")} }\nval big = summon[EnumLike[Big]]") shouldBe Nil
  }
}
