// RUN_PIPELINE_TILL: FRONTEND

package foo.bar

import com.andreromano.tracer.SomeAnnotation

@SomeAnnotation
fun test() {
    val s = MyClass().foo()
    s.<!UNRESOLVED_REFERENCE!>inc<!>() // should be an error
}
