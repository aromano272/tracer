package bla

import com.andreromano.tracer.TraceableEntity
import com.andreromano.tracer.Tracer

@TraceableEntity
interface Entity {
    val id: Tracer<String>
    val type: Tracer<String>
}

data class FooEntity(
    override val id: Tracer<String>,
    override val type: Tracer<String>,
    val title: Tracer<String>,
    val age: Tracer<Int>,
) : Entity {
    constructor(
        id: String,
        type: String,
        title: String,
        age: Int,
    ) : this(
        Tracer(id, type, "id", id),
        Tracer(id, type, "type", type),
        Tracer(id, type, "title", title),
        Tracer(id, type, "age", age),
    )
}

fun box(): String {
    return "OK"
}