// 13-spring-api: la API de transferencias del Banco en dos sabores con el mismo contrato de pruebas.
//   contract  → las pruebas HTTP abstractas (WebTestClient contra un puerto real) que pasan los dos sabores
//   mvc       → Spring MVC, JPA, Flyway, EhCache 3 (JCache) + Valkey
//   reactive  → WebFlux, corrutinas, R2DBC, Caffeine asíncrona + Valkey reactivo
rootProject.name = "spring-api"

include("contract", "mvc", "reactive")
