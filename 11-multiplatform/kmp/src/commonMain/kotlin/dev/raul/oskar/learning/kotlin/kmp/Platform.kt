package dev.raul.oskar.learning.kotlin.kmp

// expect/actual: el código común declara QUÉ necesita y cada plataforma dice CÓMO. Las funciones expect son estables;
// las clases expect siguen en Beta en 2.4.21 (el build pasa -Xexpect-actual-classes para callar el aviso). Para casi
// todo conviene más una interfaz inyectada (ver Clock en Portfolio.kt).

/** El nombre de la plataforma en la que corre: "JVM", "Android", "iOS", "JS" o "Wasm". */
expect fun platformName(): String

/**
 * Una clase expect: lo que la plataforma sabe del formato de números. Cada `actual` tiene que repetir el constructor
 * y los miembros públicos, y queda atada a la API de su plataforma.
 */
expect class NumberStyle() {
    val decimalSeparator: Char
}
