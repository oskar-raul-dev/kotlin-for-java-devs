package dev.raul.oskar.learning.kotlin.compat

/**
 * Lo que Kotlin agrega a cada `.class` para que **otro compilador de Kotlin** lo entienda: la anotación `@Metadata`
 * (versión de metadata `mv`, tipo de clase `k`, datos de Kotlin en `d1`/`d2`) y, por módulo, el archivo
 * `META-INF/<módulo>.kotlin_module`. Java no los mira; un compilador de Kotlin sí, y rechaza metadata de más de una
 * versión por delante de la suya.
 */
data class MetadataInfo(val version: List<Int>, val kind: Int, val extraInt: Int)

/** Lee `@Metadata` por reflexión de Java (no hace falta `kotlin-reflect`). `null` si la clase no es de Kotlin. */
fun metadataOf(type: Class<*>): MetadataInfo? {
    val m = type.getAnnotation(Metadata::class.java) ?: return null
    return MetadataInfo(m.metadataVersion.toList(), m.kind, m.extraInt)
}

/** `k` = 1 clase, 2 archivo (fachada `…Kt`), 3 clase sintética, 4 fachada de varios archivos, 5 parte de una fachada. */
fun kindName(kind: Int): String = when (kind) {
    1 -> "clase"
    2 -> "archivo"
    3 -> "sintética"
    4 -> "fachada múltiple"
    5 -> "parte de fachada"
    else -> "desconocido"
}

/** Los `.kotlin_module` visibles en el classpath: uno por módulo compilado con Kotlin (el track, la stdlib…). */
fun kotlinModules(loader: ClassLoader = Thread.currentThread().contextClassLoader): List<String> =
    loader.getResources("META-INF").toList().flatMap { url ->
        if (url.protocol == "jar") {
            val jar = (url.openConnection() as java.net.JarURLConnection).jarFile
            jar.entries().toList().map { it.name }.filter { it.startsWith("META-INF/") && it.endsWith(".kotlin_module") }
        } else {
            java.io.File(url.toURI()).listFiles { f -> f.name.endsWith(".kotlin_module") }?.map { "META-INF/${it.name}" }.orEmpty()
        }
    }.distinct().sorted()
