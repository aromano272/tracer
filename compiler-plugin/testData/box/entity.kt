package bla

import com.andreromano.tracer.TraceableEntity
import com.andreromano.tracer.Tracer

@TraceableEntity
interface Entity {
    val id: String
    val type: String
}

data class FooEntity(
    override val id: String,
    override val type: String,
    val title: String,
    val age: Int,
) : Entity

fun box(): String {
    return "OK"
}