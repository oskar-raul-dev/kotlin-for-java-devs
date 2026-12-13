package dev.raul.oskar.learning.kotlin.assertions

/** `./gradlew -p 05-testing run -Plesson=assertions`: el mismo error contado por cuatro estilos de aserción. */
fun main() {
    for ((style, check) in FailingChecks.all) {
        println("── $style")
        println(messageOf(check).lines().joinToString("\n") { "   $it" })
    }
}
