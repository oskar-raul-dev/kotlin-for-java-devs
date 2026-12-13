package dev.raul.oskar.learning.kotlin.k2migration

fun main() {
    println("El paso A7 de este repo:")
    A7.forEach { println("  ${it.id}: ${it.change} → ${it.testsGreen} en verde, ${it.newCompilerWarnings} avisos nuevos") }
    println("Subpaso del compilador: ${compilerSubstep(A7)?.id} · inseguros: ${unsafeSubsteps(A7, 123).map { it.id }}")
    println("Los tres avisos de K2, en ejecución con K1:")
    println("  nextId = ${nextId(Account(41, "ACC-00001234-82"))}")
    println("  boxedLongClass = ${boxedLongClass()} · javaObjectType = ${boxedLongClassK2Style()}")
    println("  arreglos con == : ${sameDigits(intArrayOf(1), intArrayOf(1))} · contentEquals: ${sameDigitsByContent(intArrayOf(1), intArrayOf(1))}")
    println("Mídelos: VERSIONS=\"1.9.22 2.4.21\" VERBOSE=1 scripts/migration-hops.sh 22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/k2migration/Warnings.kt")
}
