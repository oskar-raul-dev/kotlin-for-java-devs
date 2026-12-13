package dev.raul.oskar.learning.kotlin.boot27

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

/** Igual que en `09-spring/boot`: `runApplication` ya existía en Boot 2. */
@SpringBootApplication
@ConfigurationPropertiesScan
class BankApp

fun main(args: Array<String>) {
    runApplication<BankApp>(*args)
}
