package dev.raul.oskar.learning.kotlin.compilerplugins

/** Lo que `allOpen { annotation(…) }` abre en el build (como `@Component` con kotlin-spring). */
@Target(AnnotationTarget.CLASS)
annotation class Proxied

/** Lo que `noArg { annotation(…) }` completa con un constructor sin argumentos (como `@Entity` con kotlin-jpa). */
@Target(AnnotationTarget.CLASS)
annotation class NoArg
