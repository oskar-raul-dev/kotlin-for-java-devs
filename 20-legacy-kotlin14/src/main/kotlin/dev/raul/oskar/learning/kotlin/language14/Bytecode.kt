package dev.raul.oskar.learning.kotlin.language14

/**
 * El bytecode de la época, medido desde dentro: la versión de los `.class` y cómo se compila una lambda.
 */

/**
 * La versión mayor del `.class` de [type]: 50 = Java 6, 52 = Java 8, 55 = Java 11, 65 = Java 21. El `jvmTarget` por
 * defecto de Kotlin 1.4 es "1.6" (50): sin cambiarlo no hay métodos `default` ni `invokedynamic`. En 1.5 pasó a 1.8.
 */
fun classFileMajor(type: Class<*>): Int {
    val resource = type.name.replace('.', '/') + ".class"
    val bytes = (type.classLoader ?: ClassLoader.getSystemClassLoader()).getResourceAsStream(resource)!!
        .use { it.readBytes() }
    return ((bytes[6].toInt() and 0xff) shl 8) or (bytes[7].toInt() and 0xff)
}

/**
 * En 1.4 (backend JVM viejo, jvmTarget 1.6) cada lambda es una clase sintética propia, con un `toString()` como
 * `Function1<java.lang.String, java.lang.Integer>`. Desde 2.0 son `invokedynamic` (`…$$Lambda/0x…`): track 19 y
 * `01-language/kotlin2` lo miden del otro lado.
 */
val tickerLength: (String) -> Int = { it.length }

fun describeLambda(f: Any): String = f.toString()
