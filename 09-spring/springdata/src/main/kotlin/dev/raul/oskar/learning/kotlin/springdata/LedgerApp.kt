package dev.raul.oskar.learning.kotlin.springdata

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.resilience.annotation.EnableResilientMethods

/** `@EnableResilientMethods` activa `@Retryable` y `@ConcurrencyLimit`, que en Spring 7 son del núcleo. */
@SpringBootApplication
@EnableResilientMethods
class LedgerApp

fun main(args: Array<String>) {
    runApplication<LedgerApp>(*args)
}
