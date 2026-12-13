package dev.raul.oskar.learning.kotlin.gradle

/** Una librería del catálogo: su alias (con guiones), el módulo y la versión (o la referencia a una versión). */
data class CatalogLibrary(val alias: String, val module: String, val version: String?)

/** Lo que interesa de un `libs.versions.toml`: las versiones, las librerías y los plugins. */
data class Catalog(
    val versions: Map<String, String>,
    val libraries: List<CatalogLibrary>,
    val plugins: Map<String, String>,
) {
    /** La versión efectiva de una librería: la literal o la que apunta su `version.ref`. */
    fun versionOf(alias: String): String? = libraries.firstOrNull { it.alias == alias }?.version?.let {
        versions[it]
            ?: it
    }
}

/**
 * El accesor tipado que Gradle genera para un alias: los guiones, guiones bajos y puntos separan niveles, así que
 * `kotlinx-serialization-json` se usa como `libs.kotlinx.serialization.json`. Los plugins cuelgan de `libs.plugins`.
 */
fun accessorFor(alias: String, plugin: Boolean = false): String =
    (if (plugin) "libs.plugins." else "libs.") + alias.split('-', '_', '.').joinToString(".")

private val section = Regex("""^\[(\w+)]\s*$""")
private val entry = Regex("""^([\w.-]+)\s*=\s*(.+?)\s*$""")
private val field = Regex("""([\w.]+)\s*=\s*"([^"]*)"""")

/**
 * Lee el subconjunto de TOML que usa un catálogo de Gradle: secciones `[versions]`, `[libraries]` y `[plugins]`,
 * valores en cadena o en tabla en línea (`{ module = "…", version.ref = "…" }`). Ignora comentarios y líneas vacías.
 */
fun parseCatalog(toml: String): Catalog {
    val versions = linkedMapOf<String, String>()
    val libraries = mutableListOf<CatalogLibrary>()
    val plugins = linkedMapOf<String, String>()
    var current = ""
    for (raw in toml.lineSequence()) {
        val line = raw.substringBefore('#').trim()
        if (line.isEmpty()) continue
        section.matchEntire(line)?.let { current = it.groupValues[1] } ?: entry.matchEntire(line)?.let { match ->
            val (key, value) = match.destructured
            val fields = field.findAll(value).associate { it.groupValues[1] to it.groupValues[2] }
            when (current) {
                "versions" -> versions[key] = value.trim('"')

                "libraries" -> libraries += CatalogLibrary(
                    alias = key,
                    module = fields["module"] ?: value.trim('"').substringBeforeLast(':'),
                    version = fields["version.ref"] ?: fields["version"] ?: value.trim('"').split(':').getOrNull(2),
                )

                "plugins" -> plugins[key] = fields["id"] ?: value.trim('"')
            }
        }
    }
    return Catalog(versions, libraries, plugins)
}
