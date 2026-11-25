package dev.raul.oskar.learning.kotlin.kotlin2

/**
 * Desde 2.0 las lambdas se compilan con `invokedynamic` (como en Java): no hay una clase por lambda y `toString()`
 * cambió de `Function1<…>` (K1) a `…$$Lambda/0x…`. Un log o una prueba que comparaba ese texto se rompe al migrar.
 */
fun describeLambda(f: () -> Unit): String = f.toString()

/**
 * `@JvmSerializableLambda` [1.8] vuelve a generar una clase para esa lambda: es `Serializable` y su `toString()` es
 * otra vez el de K1 (`Function0<kotlin.Unit>` en este módulo, medido con la demo). Para todo el módulo existe
 * `-Xlambdas=class`.
 */
val serializableTask: () -> Unit = @JvmSerializableLambda { }

val plainTask: () -> Unit = { }
