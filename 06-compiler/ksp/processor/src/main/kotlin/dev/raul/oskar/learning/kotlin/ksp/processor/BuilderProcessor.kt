package dev.raul.oskar.learning.kotlin.ksp.processor

import com.google.devtools.ksp.ApiFeatures
import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFile
import com.google.devtools.ksp.symbol.Visibility
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo

/** El nombre completo de la anotación que busca el procesador (la anotación vive en el módulo que la usa). */
const val GENERATE_BUILDER = "dev.raul.oskar.learning.kotlin.ksp.GenerateBuilder"

/**
 * El punto de entrada: KSP lo encuentra con `ServiceLoader` (archivo `META-INF/services/…SymbolProcessorProvider`),
 * el mismo mecanismo que los procesadores de anotaciones de Java (`javax.annotation.processing.Processor`).
 */
class BuilderProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        BuilderProcessor(environment.codeGenerator, environment.logger)
}

/**
 * Por cada clase con `@GenerateBuilder` genera `<Clase>Builder` y `build<Clase> { }`, y al final un registro con todos
 * (`GeneratedBuilders`). Lo que un procesador KSP puede y no puede hacer:
 *  - Lee **símbolos de Kotlin** (nulabilidad, parámetros con valor por defecto, `data`), no stubs de Java como kapt.
 *  - Solo **genera archivos nuevos**: no puede agregar un método a `Transfer` (eso es trabajo de un plugin del compilador).
 *  - Reporta errores con `logger.error(mensaje, símbolo)`: el error apunta a la línea del código del usuario.
 */
class BuilderProcessor(private val codeGenerator: CodeGenerator, private val logger: KSPLogger) : SymbolProcessor {

    private val generated = mutableListOf<Pair<String, KSFile>>()

    // KSP 2.3 pide declarar qué características nuevas del lenguaje entiende el procesador (campos de respaldo
    // explícitos, parámetros de contexto); `validate()` sin esto está deprecado. Este procesador no usa ninguna.
    private val features = object : ApiFeatures {}

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver.getSymbolsWithAnnotation(GENERATE_BUILDER).toList()
        // Lo que todavía no se puede resolver (tipos que genera otro procesador en esta ronda) se devuelve: KSP lo
        // vuelve a pasar en la ronda siguiente.
        val (ready, deferred) = symbols.partition { it.validate(apiFeatures = features) }
        ready.forEach { symbol ->
            val cls = symbol as? KSClassDeclaration
            if (cls == null || cls.classKind != ClassKind.CLASS) {
                logger.error("@GenerateBuilder solo se aplica a clases (no a interfaces, objetos ni enums)", symbol)
                return@forEach
            }
            val constructor = cls.primaryConstructor
            if (constructor == null || constructor.getVisibility() == Visibility.PRIVATE) {
                logger.error("@GenerateBuilder necesita un constructor primario no privado en ${cls.simpleName.asString()}", cls)
                return@forEach
            }
            generateBuilder(cls)
        }
        return deferred
    }

    /**
     * Un archivo por clase, **aislado** (`aggregating = false`): solo depende del archivo de esa clase, así que el build
     * incremental lo regenera únicamente cuando ese archivo cambia.
     */
    private fun generateBuilder(cls: KSClassDeclaration) {
        val target = cls.toClassName()
        val builder = ClassName(target.packageName, "${target.simpleName}Builder")
        val params = cls.primaryConstructor!!.parameters

        val type = TypeSpec.classBuilder(builder)
            .addKdoc("Generado por BuilderProcessor desde [%T]. No editar: se regenera en cada compilación.", target)
        val args = CodeBlock.builder()
        for (p in params) {
            val name = p.name!!.asString()
            val typeName = p.type.toTypeName()
            type.addProperty(
                PropertySpec.builder(name, typeName.copy(nullable = true)).mutable().initializer("null").build(),
            )
            // Un nullable que nadie asignó viaja como null; un no nullable sin valor es un error al construir.
            if (typeName.isNullable) args.add("%N = %N,\n", name, name)
            else args.add("%N = checkNotNull(%N) { %S },\n", name, name, "falta '$name' para construir ${target.simpleName}")
        }
        type.addFunction(
            FunSpec.builder("build").returns(target)
                .addCode(CodeBlock.builder().add("return %T(\n", target).indent().add(args.build()).unindent().add(")\n").build())
                .build(),
        )

        val dsl = FunSpec.builder("build${target.simpleName}")
            .addParameter("block", LambdaTypeName.get(receiver = builder, returnType = UNIT))
            .returns(target)
            .addStatement("return %T().apply(block).build()", builder)
            .build()

        val file = cls.containingFile!!
        FileSpec.builder(builder).addType(type.build()).addFunction(dsl).build()
            .writeTo(codeGenerator, aggregating = false, originatingKSFiles = listOf(file))
        generated += target.canonicalName to file
    }

    /**
     * Al terminar todas las rondas: un registro con todas las clases. Es **agregado** (`aggregating = true`): depende de
     * todos los archivos anotados, y cualquier cambio en cualquiera lo regenera.
     */
    override fun finish() {
        if (generated.isEmpty()) return
        val pkg = generated.first().first.substringBeforeLast('.')
        val names = PropertySpec.builder("names", LIST.parameterizedBy(STRING))
            .initializer("listOf(%L)", generated.joinToString { "\"${it.first}\"" })
            .build()
        val registry = TypeSpec.objectBuilder("GeneratedBuilders").addProperty(names).build()
        FileSpec.builder(pkg, "GeneratedBuilders").addType(registry).build()
            .writeTo(codeGenerator, Dependencies(aggregating = true, *generated.map { it.second }.distinct().toTypedArray()))
    }
}
