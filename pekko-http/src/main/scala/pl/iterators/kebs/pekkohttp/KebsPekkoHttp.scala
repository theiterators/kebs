package pl.iterators.kebs.pekkohttp

import pl.iterators.kebs.pekkohttp.matchers.KebsPekkoHttpMatchers
import pl.iterators.kebs.pekkohttp.unmarshallers.KebsPekkoHttpUnmarshallers

// value classes and types with a converter, as parameters and in paths; enums come with KebsPekkoHttpEnums and KebsPekkoHttpValueEnums
trait KebsPekkoHttp extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpMatchers
