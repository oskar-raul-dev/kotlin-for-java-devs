// 09-spring: Spring Boot desde Kotlin. Un subproyecto por lección, porque cada una es su propia aplicación (MVC y
// WebFlux no pueden convivir en un mismo classpath: con los dos starters gana MVC).
rootProject.name = "spring"

include("boot", "springdata", "webflux", "springtesting")
