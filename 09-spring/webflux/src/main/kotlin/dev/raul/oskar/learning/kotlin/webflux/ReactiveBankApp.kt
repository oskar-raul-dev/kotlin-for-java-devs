package dev.raul.oskar.learning.kotlin.webflux

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/** La misma forma que en MVC: lo que cambia es el starter (WebFlux sobre Netty) y las firmas de los handlers. */
@SpringBootApplication
class ReactiveBankApp

fun main(args: Array<String>) {
    runApplication<ReactiveBankApp>(*args)
}
