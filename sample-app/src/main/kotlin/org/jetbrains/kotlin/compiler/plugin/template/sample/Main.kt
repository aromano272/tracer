package org.jetbrains.kotlin.compiler.plugin.template.sample

import org.jetbrains.kotlin.compiler.plugin.template.SomeAnnotation

@SomeAnnotation
class SampleClass {
    fun greet(): String = "Hello from SampleClass!"
}

fun main() {
    println(SampleClass().greet())
}
