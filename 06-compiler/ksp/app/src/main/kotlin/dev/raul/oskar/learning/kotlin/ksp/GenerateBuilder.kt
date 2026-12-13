package dev.raul.oskar.learning.kotlin.ksp

/**
 * Marca una clase para que `BuilderProcessor` (subproyecto `:ksp:processor`) le genere un builder. `SOURCE`: KSP
 * lee el código fuente, así que la anotación no necesita sobrevivir en el bytecode (las de APT de Java tampoco).
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class GenerateBuilder
