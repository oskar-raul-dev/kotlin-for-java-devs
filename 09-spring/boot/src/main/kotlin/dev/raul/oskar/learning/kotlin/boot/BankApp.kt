package dev.raul.oskar.learning.kotlin.boot

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

/**
 * La aplicación: en Java, `public static void main` con `SpringApplication.run(BankApp.class, args)`. En Kotlin,
 * `runApplication<BankApp>(*args)`, una función `inline` con `reified` que pasa la clase sola.
 * `@ConfigurationPropertiesScan` registra las clases `@ConfigurationProperties` del paquete (aquí, [BankProperties]).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
class BankApp

fun main(args: Array<String>) {
    runApplication<BankApp>(*args)
}
