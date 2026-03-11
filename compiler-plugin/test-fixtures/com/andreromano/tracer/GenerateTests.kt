package com.andreromano.tracer

import com.andreromano.tracer.runners.AbstractJvmBoxTest
import com.andreromano.tracer.runners.AbstractJvmDiagnosticTest
import com.andreromano.tracer.runners.AbstractSerializationFirLightTreeAsmLikeInstructionsListingTest
import org.jetbrains.kotlin.generators.dsl.junit5.generateTestGroupSuiteWithJUnit5

fun main() {
    generateTestGroupSuiteWithJUnit5 {
        testGroup(testDataRoot = "compiler-plugin/testData", testsRoot = "compiler-plugin/test-gen") {
            testClass<AbstractJvmDiagnosticTest> {
                model("diagnostics")
            }

            testClass<AbstractJvmBoxTest> {
                model("box")
            }

            testClass<AbstractSerializationFirLightTreeAsmLikeInstructionsListingTest> {
                model("box")
            }

        }
    }
}
