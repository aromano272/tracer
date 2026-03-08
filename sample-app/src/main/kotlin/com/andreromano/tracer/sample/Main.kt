package com.andreromano.tracer.sample

import com.andreromano.tracer.SomeAnnotation

@SomeAnnotation
class SampleClass {
    fun greet(): String = "Hello from SampleClass!"
}

fun main() {
    println(SampleClass().greet())
}
