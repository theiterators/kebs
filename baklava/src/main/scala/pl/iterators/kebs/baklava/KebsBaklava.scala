package pl.iterators.kebs.baklava

import pl.iterators.kebs.baklava.params.KebsBaklavaParams
import pl.iterators.kebs.baklava.schema.KebsBaklavaSchema

// value classes and types with a converter, as parameters and in schemas; enums come with KebsBaklavaEnums and KebsBaklavaValueEnums
trait KebsBaklava extends KebsBaklavaParams with KebsBaklavaSchema
