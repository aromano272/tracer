package com.andreromano.tracer.ir

import com.sun.tools.javac.code.TypeAnnotationPosition.field
import com.sun.tools.javac.tree.TreeInfo.symbol
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.descriptors.DescriptorVisibilities
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.UNDEFINED_OFFSET
import org.jetbrains.kotlin.ir.builders.declarations.addConstructor
import org.jetbrains.kotlin.ir.builders.declarations.addValueParameter
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrField
import org.jetbrains.kotlin.ir.declarations.IrValueParameter
import org.jetbrains.kotlin.ir.declarations.createBlockBody
import org.jetbrains.kotlin.ir.expressions.IrConstructorCall
import org.jetbrains.kotlin.ir.expressions.IrDelegatingConstructorCall
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.IrFieldAccessExpression
import org.jetbrains.kotlin.ir.expressions.IrStatementOrigin
import org.jetbrains.kotlin.ir.expressions.impl.IrConstImpl
import org.jetbrains.kotlin.ir.expressions.impl.IrConstructorCallImpl
import org.jetbrains.kotlin.ir.expressions.impl.IrDelegatingConstructorCallImpl
import org.jetbrains.kotlin.ir.expressions.impl.IrDelegatingConstructorCallImplRaw
import org.jetbrains.kotlin.ir.expressions.impl.IrGetValueImpl
import org.jetbrains.kotlin.ir.expressions.impl.fromSymbolOwner
import org.jetbrains.kotlin.ir.interpreter.hasAnnotation
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.classOrNull
import org.jetbrains.kotlin.ir.types.typeWith
import org.jetbrains.kotlin.ir.util.constructors
import org.jetbrains.kotlin.ir.util.defaultConstructor
import org.jetbrains.kotlin.ir.util.defaultType
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.util.hasEqualFqName
import org.jetbrains.kotlin.ir.util.isInterface
import org.jetbrains.kotlin.ir.util.primaryConstructor
import org.jetbrains.kotlin.ir.util.properties
import org.jetbrains.kotlin.ir.visitors.IrElementTransformerVoid
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.SpecialNames

class TracerTransformer(pluginContext: IrPluginContext) : IrElementTransformerVoid() {

    private val tracerClass = pluginContext.referenceClass(
        ClassId.fromString("com/andreromano/tracer/Tracer")
    )
    private val tracerConstructor = tracerClass?.constructors?.single()

    private val traceableEntityAnnotation = ClassId.fromString("com/andreromano/tracer/TraceableEntity")

    private val irFactory = pluginContext.irFactory
    private val irBuiltIns = pluginContext.irBuiltIns

    override fun visitClass(declaration: IrClass): IrStatement {
        tracerClass ?: return super.visitClass(declaration)
        tracerConstructor ?: return super.visitClass(declaration)
        if (!declaration.isTraceableEntity()) return super.visitClass(declaration)

        // TODO(aromano): cleanup this condition, hardcoded
        if (declaration.defaultType.isInterface()) {
            declaration.properties.forEach { prop ->
                val getter = prop.getter ?: return@forEach
                val newType = tracerClass.typeWith(getter.returnType)
                getter.returnType = newType
            }
            return super.visitClass(declaration)
        }

        // Rewrite constructor parameter types: String -> Tracer<String>
        val primaryConstructor = declaration.primaryConstructor ?: return super.visitClass(declaration)
        val paramTypeMap = mutableMapOf<IrValueParameter, IrType>()

        // rewrite each param type: String -> Tracer<String>
        val originalParamTypes = primaryConstructor.parameters.map { it.name to it.type }
        primaryConstructor.parameters.forEach { param ->
            param.type = tracerClass.typeWith(param.type)
        }

        // TODO(aromano): also test abstract classes, non-data classes
        // Rewrite the backing fields and getters
        declaration.properties.forEach { prop ->
            val field = prop.backingField ?: return@forEach
            val newType = tracerClass.typeWith(field.type)
            field.type = newType
            prop.getter?.returnType = newType
        }

        val secondaryConstructor = declaration.addConstructor {
            isPrimary = false
            visibility = DescriptorVisibilities.PUBLIC
        }
        originalParamTypes.forEach { (name, type) ->
            secondaryConstructor.addValueParameter(name, type)
        }
        // TODO(aromano): hardcoded
        // find the id and type params in the secondary constructor
        val idParam = secondaryConstructor.parameters.first { it.name.asString() == "id" }
        val typeParam = secondaryConstructor.parameters.first { it.name.asString() == "type" }

        secondaryConstructor.body = irFactory.createBlockBody(UNDEFINED_OFFSET, UNDEFINED_OFFSET) {
            statements += IrDelegatingConstructorCallImpl(
                startOffset = UNDEFINED_OFFSET,
                endOffset = UNDEFINED_OFFSET,
                type = irBuiltIns.unitType,
                symbol = primaryConstructor.symbol,
                typeArgumentsCount = primaryConstructor.typeParameters.size,
            ).apply {
                secondaryConstructor.parameters.forEachIndexed { i, param ->
                    val tracerCall = IrConstructorCallImpl.fromSymbolOwner(
                        type = tracerClass.typeWith(param.type),
                        constructorSymbol = tracerConstructor.owner.symbol,
                    ).apply {
                        typeArguments[0] = param.type
                        // TODO(aromano): hardcoded order
                        arguments[0] = IrGetValueImpl(UNDEFINED_OFFSET, UNDEFINED_OFFSET, idParam.symbol)
                        arguments[1] = IrGetValueImpl(UNDEFINED_OFFSET, UNDEFINED_OFFSET, typeParam.symbol)
                        arguments[2] = IrConstImpl.string(UNDEFINED_OFFSET, UNDEFINED_OFFSET, irBuiltIns.stringType, param.name.toString())
                        arguments[3] = IrGetValueImpl(UNDEFINED_OFFSET, UNDEFINED_OFFSET, param.symbol)
                    }
                    arguments[i] = tracerCall
                }
            }
        }

        return super.visitClass(declaration)
    }

    private fun IrClass.isTraceableEntity() = (superTypes + defaultType).any {
        // TODO(aromano): validate superTypes and defaultType, i want the user to be able to annotate some baseclass or the class itself
        it.classOrNull?.owner?.hasAnnotation(traceableEntityAnnotation) ?: false
    }

}