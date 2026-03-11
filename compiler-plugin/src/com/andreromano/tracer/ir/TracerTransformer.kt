package com.andreromano.tracer.ir

import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.visitors.IrElementTransformerVoid

class TracerTransformer(pluginContext: IrPluginContext) : IrElementTransformerVoid() {
}