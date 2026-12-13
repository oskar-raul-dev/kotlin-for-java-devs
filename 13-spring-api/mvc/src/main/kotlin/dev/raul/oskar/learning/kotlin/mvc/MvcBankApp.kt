package dev.raul.oskar.learning.kotlin.mvc

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching
import org.springframework.resilience.annotation.EnableResilientMethods

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableCaching
@EnableResilientMethods
class MvcBankApp

fun main(args: Array<String>) {
    runApplication<MvcBankApp>(*args)
}
