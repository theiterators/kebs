package pl.iterators.kebs.jsonschema

import com.github.andyglow.json.JsonFormatter
import com.github.andyglow.jsonschema.AsValue
import json.schema.Version.Draft07
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class JsonSchemaTests extends AnyFunSuite with Matchers {
  object KebsProtocol extends KebsJsonSchema

  private def printed[T](implicit wrapper: JsonSchemaWrapper[T]): String =
    JsonFormatter.format(AsValue.schema(wrapper.schema, Draft07("id"))).filterNot(_.isWhitespace)

  test("the schema of a case class, where a class with one field is an object and an AnyVal is its value") {
    import KebsProtocol._
    "implicitly[JsonSchemaWrapper[Sample]]" should compile
    printed[Sample] shouldBe
    """{"$schema":"http://json-schema.org/draft-07/schema#","$id":"id","type":"object","additionalProperties":false,"properties":{""" +
    """"someNumber":{"type":"integer"},"someText":{"type":"string"},"arrayOfNumbers":{"type":"array","items":{"type":"integer"}},""" +
    """"wrappedNumber":{"type":"object","additionalProperties":false,"properties":{"int":{"type":"integer"}},"required":["int"]},""" +
    """"wrappedNumberAnyVal":{"type":"integer"}},""" +
    """"required":["someNumber","someText","arrayOfNumbers","wrappedNumber","wrappedNumberAnyVal"]}"""
  }
}
