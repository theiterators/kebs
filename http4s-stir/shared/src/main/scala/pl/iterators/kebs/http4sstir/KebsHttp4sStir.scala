package pl.iterators.kebs.http4sstir

import pl.iterators.kebs.http4sstir.matchers.KebsHttp4sStirMatchers
import pl.iterators.kebs.http4sstir.unmarshallers.KebsHttp4sStirUnmarshallers

// value classes and types with a converter, as parameters and in paths; enums come with KebsHttp4sStirEnums and KebsHttp4sStirValueEnums
trait KebsHttp4sStir extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirMatchers
