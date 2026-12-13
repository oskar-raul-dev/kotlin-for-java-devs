package dev.raul.oskar.learning.kotlin.bytecode

/** `./gradlew -p 06-compiler :bytecode:run --console=plain`: javap sobre las construcciones de la lección. */
fun main() {
    for (type in listOf(Account::class.java, TransferId::class.java, Money::class.java, TickRecord::class.java)) {
        println("===== javap -p ${type.simpleName}")
        println(javap(type))
    }
    println("===== javap -p TransferId\$Companion")
    println(javap("TransferId\$Companion"))
    println("===== javap -p ConstructsKt (funciones de nivel superior)")
    println(javap("ConstructsKt"))
    println("===== javap -c ConstructsKt: instrucciones de threeInlined frente a threeCalls")
    val code = javap("ConstructsKt", "-p", "-c")
    println("threeInlined: ${instructionCount(code, "threeInlined")} instrucciones · threeCalls: ${instructionCount(code, "threeCalls")}")
}
