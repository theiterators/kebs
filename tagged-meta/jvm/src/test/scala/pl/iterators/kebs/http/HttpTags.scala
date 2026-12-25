package pl.iterators.kebs.http

import pl.iterators.kebs.tag.meta.tagged
import pl.iterators.kebs.tagged._

import java.net.URI
import java.util.UUID

// for the tests of the HTTP modules; on Scala 3 kebs-opaque has it, as opaque types
@tagged trait HttpTags {
  trait IdTag
  type Id = Long @@ IdTag

  trait TestIdTag
  type TestId = UUIDId @@ TestIdTag

  trait TestDoubleTag
  type TestDouble = Double @@ TestDoubleTag

  type UUIDId = UUID

  trait TestTaggedUriTag
  type TestTaggedUri = URI @@ TestTaggedUriTag

  trait AgeTag
  type Age = Int @@ AgeTag
  object Age {
    def validate(value: Int): Either[String, Int] =
      if (value < 0) Left("No going back, sorry") else Right(value)
  }
}

object HttpTags extends HttpTags
