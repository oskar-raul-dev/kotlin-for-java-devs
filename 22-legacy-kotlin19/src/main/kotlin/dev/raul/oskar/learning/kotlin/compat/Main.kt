package dev.raul.oskar.learning.kotlin.compat

fun main() {
    for (type in listOf(MetadataInfo::class.java, Class.forName("dev.raul.oskar.learning.kotlin.compat.QuotesApi"), KotlinVersion::class.java, String::class.java)) {
        val info = metadataOf(type)
        println("${type.name}: ${info?.let { "metadata ${it.version.joinToString(".")} · ${kindName(it.kind)}" } ?: "no es de Kotlin"}")
    }
    println("Módulos de Kotlin en el classpath: ${kotlinModules()}")
    println("Firmas de la fachada QuotesApi:")
    facadeSignatures().forEach { println("  $it") }
}
