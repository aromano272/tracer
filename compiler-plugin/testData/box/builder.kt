package bla

import com.andreromano.tracer.TraceableBuilder
import com.andreromano.tracer.Tracers

@TraceableBuilder
class Builder {
    val field: String = ""

    @Tracers
    val tracers: Map<String, String> = mapOf()
}
