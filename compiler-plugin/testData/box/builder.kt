package bla

import com.andreromano.tracer.TraceableBuilder
import com.andreromano.tracer.TraceableEntity
import com.andreromano.tracer.Tracer
import com.andreromano.tracer.Tracers

@TraceableBuilder
class Builder {
    var bTitle: String? = null
    var bAge: Int? = null
    var bName: String? = null

    @Tracers
    val tracers: MutableMap<String, Tracer> = mutableMapOf()
}

@TraceableEntity
interface Entity {
    val id: String
    val type: String
}

data class FooEntity(
    override val id: String,
    val title: String,
    val age: Int,
) : Entity {
    override val type: String = "Foo"
}

data class BarEntity(
    override val id: String,
    val name: String,
) : Entity {
    override val type: String = "Bar"
}

data class EntityDictionary(
    val entities: MutableList<Entity> = mutableListOf()
) {
    fun getEntity(index: Int): Entity = entities[index]!!
}

fun box(): String {
    val builder = Builder()
    val foo = FooEntity("foo-id", "title", 2)
    val bar = BarEntity("bar-id", "name")
    val dict = EntityDictionary(mutableListOf(foo, bar))

    val entityFoo = dict.getEntity(0) as FooEntity
    builder.bTitle = entityFoo.title
    builder.bAge = entityFoo.age
    builder.bName = (dict.getEntity(1) as BarEntity).name

    return "OK".takeIf {
        builder.tracers.size == 3
    } ?: "NOK"
}