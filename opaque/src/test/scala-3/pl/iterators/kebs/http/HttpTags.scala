package pl.iterators.kebs.http

import pl.iterators.kebs.opaque.Opaque

import java.net.URI
import java.util.UUID

// for the tests of the HTTP modules; on Scala 2 kebs-tagged-meta has it, as tagged types
object HttpTags {
  opaque type TestTaggedUri = URI
  object TestTaggedUri extends Opaque[TestTaggedUri, URI]

  opaque type TestId = UUID
  object TestId extends Opaque[TestId, UUID]

  opaque type Id = Long
  object Id extends Opaque[Id, Long]

  opaque type TestDouble = Double
  object TestDouble extends Opaque[TestDouble, Double]

  opaque type Age = Int
  object Age extends Opaque[Age, Int] {
    override def validate(value: Int): Either[String, Age] =
      if (value < 0) Left("No going back, sorry") else Right(value)
  }
}
