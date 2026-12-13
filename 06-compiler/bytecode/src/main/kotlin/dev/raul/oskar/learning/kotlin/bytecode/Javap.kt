package dev.raul.oskar.learning.kotlin.bytecode

import java.io.PrintWriter
import java.io.StringWriter
import java.nio.file.Path
import java.util.spi.ToolProvider

/**
 * `javap` sin lanzar otro proceso: el JDK expone sus herramientas por `ToolProvider` (desde Java 9). Se busca el
 * directorio de clases desde la propia clase (`codeSource`), así funciona igual desde Gradle, IntelliJ o `Main`.
 *
 * Opciones útiles: `-p` (también privados), `-c` (instrucciones), `-v` (todo: constant pool, atributos, `@Metadata`).
 * El paquete del curso se recorta para que la salida se lea mejor.
 */
fun javap(type: Class<*>, vararg options: String = arrayOf("-p")): String {
    val tool = ToolProvider.findFirst("javap").orElseThrow { IllegalStateException("javap no está en este JDK") }
    val classes = Path.of(type.protectionDomain.codeSource.location.toURI()).toString()
    val out = StringWriter()
    val code = tool.run(PrintWriter(out), PrintWriter(out), *options, "-cp", classes, type.name)
    check(code == 0) { "javap terminó con $code:\n$out" }
    return out.toString().replace("dev.raul.oskar.learning.kotlin.bytecode.", "")
}

/** Igual, por nombre: para clases que Kotlin genera y no tienen nombre en el código (`LedgersKt`, `Money$Companion`). */
fun javap(className: String, vararg options: String = arrayOf("-p")): String =
    javap(Class.forName("dev.raul.oskar.learning.kotlin.bytecode.$className"), *options)

/** Las firmas de los métodos (las líneas con paréntesis), sin `static {}`: para comparar sin depender del orden. */
fun signatures(listing: String): List<String> =
    listing.lines().map { it.trim() }.filter { "(" in it && it.endsWith(";") }.sorted()

/** Cuántas instrucciones tiene el cuerpo de un método en la salida de `javap -c` (para medir el costo de `inline`). */
fun instructionCount(listingWithCode: String, method: String): Int {
    val lines = listingWithCode.lines()
    val start = lines.indexOfFirst { it.contains(" $method(") && it.trim().endsWith(";") }
    require(start >= 0) { "no encontré $method" }
    return lines.drop(start + 2).takeWhile { it.isNotBlank() && it.trim().first().isDigit() }.size
}
