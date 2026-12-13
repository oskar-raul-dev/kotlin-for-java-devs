package dev.raul.oskar.learning.kotlin.android14

fun main() {
    val fragment = BalanceFragment()
    fragment.onCreateView()
    fragment.showBalance("1,250.00 USD")
    println("Synthetics: ${fragment.balance.text}")
    fragment.onDestroyView()
    val crash = runCatching { fragment.showBalance("1,300.00 USD") }.exceptionOrNull()
    println("Después de onDestroyView: ${crash?.javaClass?.simpleName}")

    val reused = BalanceFragment(Layouts::itemMovement).apply { onCreateView() }
    println("Id repetido en otro layout: ${runCatching { reused.balance }.exceptionOrNull()?.javaClass?.simpleName}")

    val binding = BindingBalanceFragment().apply { onCreateView(); showBalance("1,250.00 USD") }
    binding.onDestroyView()
    println("ViewBinding tarde: se ignora = ${!binding.showBalanceIfAlive("1,300.00 USD")}")

    println("Fragmentos de 2020 para leer:")
    listOf("BalanceActivity.kt.txt", "BalanceFragment.kt.txt", "build.gradle.txt", "Movement.kt.txt").forEach {
        println("  src/main/resources/android14/legacy/$it")
    }
}
