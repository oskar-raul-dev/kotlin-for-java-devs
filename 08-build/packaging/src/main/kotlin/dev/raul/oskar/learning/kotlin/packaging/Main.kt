package dev.raul.oskar.learning.kotlin.packaging

import kotlinx.serialization.json.Json
import java.io.File

/**
 * El conciliador como herramienta de línea de comandos:
 *
 * ```
 * reconcile [extracto.csv ledger.csv] [--json]
 * ```
 *
 * Sin archivos usa los de muestra que van dentro del paquete (`statement.csv` y `ledger.csv` de `sample/`, recursos
 * del classpath: en el binario nativo hay que incluirlos a mano con `-H:IncludeResources`). Corre igual como fat jar,
 * distribución, imagen de jlink o binario nativo.
 */
fun main(args: Array<String>) {
    val files = args.filterNot { it.startsWith("--") }
    val (statement, ledger) = if (files.size == 2) {
        File(files[0]).readText() to File(files[1]).readText()
    } else {
        resource("/sample/statement.csv") to resource("/sample/ledger.csv")
    }
    val result = reconcile(parseStatement(statement), parseLedger(ledger))
    println(if ("--json" in args) Json.encodeToString(Reconciliation.serializer(), result) else result.report())
}

private fun resource(path: String): String =
    checkNotNull(Reconciliation::class.java.getResource(path)) { "falta el recurso $path" }.readText()
