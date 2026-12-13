# 01 · `boot` — Plugin `kotlin-spring`, constructor injection, `@ConfigurationProperties`, validación

<!-- toc -->
## Índice

- [01 · `boot` — Plugin `kotlin-spring`, constructor injection, `@ConfigurationProperties`, validación](#01--boot--plugin-kotlin-spring-constructor-injection-configurationproperties-validación)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El build: un módulo por lección](#1-el-build-un-módulo-por-lección)
    - [2. `kotlin-spring`: clases abiertas para los proxies](#2-kotlin-spring-clases-abiertas-para-los-proxies)
    - [3. Inyección por constructor y `runApplication`](#3-inyección-por-constructor-y-runapplication)
    - [4. `@ConfigurationProperties` inmutables (y el YAML que pierde la escala)](#4-configurationproperties-inmutables-y-el-yaml-que-pierde-la-escala)
    - [5. Validación y el *use-site target*: lo que cambió en 2.4](#5-validación-y-el-use-site-target-lo-que-cambió-en-24)
    - [6. Jackson 3 y el módulo de Kotlin (otra medición)](#6-jackson-3-y-el-módulo-de-kotlin-otra-medición)
    - [7. Errores como `ProblemDetail`](#7-errores-como-problemdetail)
    - [8. Probar con el DSL de Kotlin de MockMvc](#8-probar-con-el-dsl-de-kotlin-de-mockmvc)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `09-spring` (módulo `boot`; Spring Boot 4.2, Spring Framework 7.1) · **Paquete:** `dev.raul.oskar.learning.kotlin.boot` · **Caso:** Banco
**Enlaces:** [temario](../../Temario.md#09--boot--plugin-kotlin-spring-constructor-injection-configurationproperties-validación) · [ejercicios](../../../09-spring/boot/src/main/kotlin/dev/raul/oskar/learning/kotlin/boot/Exercises.md) · [código](../../../09-spring/boot/src/main/kotlin/dev/raul/oskar/learning/kotlin/boot/) · [pruebas](../../../09-spring/boot/src/test/kotlin/dev/raul/oskar/learning/kotlin/boot/BootTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir una aplicación Spring Boot en Kotlin idiomático: qué hacen los plugins del compilador, cómo se inyecta y se
configura sin `@Autowired` ni setters, y dónde se rompen la validación y la nulabilidad. El caso es la API REST de
transferencias del Banco: `POST /transfers` con validación, límites en `@ConfigurationProperties` y los errores de
dominio traducidos a `ProblemDetail`. Varias trampas del temario se **midieron** aquí, y dos resultaron distintas de lo
esperado.

[↑ Volver al índice](#índice)

## Teoría

### 1. El build: un módulo por lección

`09-spring` es un build con un subproyecto por lección (`boot`, y después `springdata`, `webflux`, `springtesting`):
cada una es su propia aplicación, y MVC y WebFlux no pueden convivir en un mismo classpath (con los dos starters gana
MVC). Las versiones las fija el BOM de Spring Boot 4.2.0 (`platform(SpringBootPlugin.BOM_COORDINATES)`), que trae
Kotlin 2.4.21, kotlinx-coroutines 1.11.0, Hibernate 7.4.15 y los mismos drivers que la base: no hay choque. En Boot 4
los starters se dividieron por tecnología: `spring-boot-starter-webmvc` y, para las pruebas,
`spring-boot-starter-webmvc-test` (con `@AutoConfigureMockMvc` en un paquete nuevo). → [Spring Boot: Kotlin
support][boot-kotlin]

[↑ Volver al índice](#índice)

### 2. `kotlin-spring`: clases abiertas para los proxies

Las clases de Kotlin son `final` por defecto. Spring implementa `@Transactional`, `@Validated`, `@Async` o `@Cacheable`
con proxies por **subclase** (CGLIB): una clase `final` no se puede extender. El plugin `kotlin-spring` (un *all-open*
preconfigurado) abre las clases anotadas con `@Component` y derivadas (`@Service`, `@RestController`…), `@Transactional`,
`@Async`, `@Cacheable` y `@SpringBootTest`. `TransferService` lleva `@Validated`: Spring lo envuelve en un proxy, y la
prueba `the service is an open CGLIB proxy thanks to kotlin-spring` comprueba que la clase no es `final`. Sin el
plugin, el proxy falla al crearse o la anotación no tiene efecto. → [All-open compiler plugin][all-open]

[↑ Volver al índice](#índice)

### 3. Inyección por constructor y `runApplication`

En Java se veía `@Autowired` en campos; en Kotlin, el constructor primario es la inyección: `class
TransferService(private val ledger: InMemoryLedger, private val properties: BankProperties)`. Con un solo constructor,
Spring lo usa sin anotación. Las dependencias son `val` (inmutables) y la clase se puede instanciar a mano en una prueba
sin contenedor. `runApplication<BankApp>(*args)` es una función `inline` con `reified` que pasa la clase sin `::class.java`.
→ [Spring Framework: Kotlin][fw-kotlin]

[↑ Volver al índice](#índice)

### 4. `@ConfigurationProperties` inmutables (y el YAML que pierde la escala)

`BankProperties` es una `data class` enlazada **por constructor** desde `bank.*` de `application.yml`, registrada con
`@ConfigurationPropertiesScan`. En Boot 3+ no hace falta `@ConstructorBinding` con un solo constructor (en Boot 2.7,
sí: `21 · boot27`). Con `@Validated`, una propiedad inválida tira el arranque, no el primer uso. La trampa medida: en
YAML, `max-transfer: 5000.00` es un número de punto flotante, y al `BigDecimal` llega `5000.0` (escala 1); por eso va
entre comillas (prueba `an unquoted decimal in YAML loses its scale`). Con dinero, la escala importa. → [Type-safe
configuration properties][external-config]

[↑ Volver al índice](#índice)

### 5. Validación y el *use-site target*: lo que cambió en 2.4

Una anotación en un parámetro del constructor que también es propiedad (`@NotBlank val from: String`) puede ir a varios
lugares del bytecode: el parámetro, el campo, el getter. Hibernate Validator mira **campos y getters**, no parámetros
del constructor. Medido con `kotlinc` y reflexión, sin destino explícito:

| Kotlin | Parámetro | Campo | Getter | Bean Validation |
|---|---|---|---|---|
| 2.1.21 – 2.3.21 | sí | no | no | **no valida**, sin error ni aviso |
| 2.4.21 | sí | sí | no | valida |

Kotlin 2.4.0 estabilizó las reglas nuevas de destino por defecto (que 2.2 había traído como *preview*). El código que
se escriba para 2.4 funciona sin `@field:`, pero el mismo código compilado con 2.3 valida en silencio nada. La lección
usa `@field:` explícito en `TransferRequest`, que funciona igual en todas las versiones (prueba `without a use-site
target the annotation also reaches the field in Kotlin 2_4`). Los campos de la petición son nullable a propósito: así
un campo que falta llega a la validación (un error por campo) en vez de romper en Jackson con un 400 genérico. →
[Annotation use-site targets][annotations], [What's new in Kotlin 2.4.0][whatsnew24]

[↑ Volver al índice](#índice)

### 6. Jackson 3 y el módulo de Kotlin (otra medición)

Boot 4 usa Jackson 3 (`tools.jackson`). La creencia de siempre es "sin `jackson-module-kotlin` no se puede leer una
`data class`, porque no hay constructor vacío". Medido: **sí se puede**, porque el plugin de Spring Boot compila Kotlin
con `-java-parameters` y Jackson 3 lee los nombres de los parámetros del constructor. Lo que falla sin el módulo es lo
que es de Kotlin: los **valores por defecto** (un campo omitido llega `null` a un parámetro no nulo) y la nulabilidad
(prueba `without the Kotlin module Jackson ignores default values`). La lección declara el módulo; Boot lo registra solo.

[↑ Volver al índice](#índice)

### 7. Errores como `ProblemDetail`

`BankException` es una jerarquía sellada: cada error sabe su estado HTTP y su "tipo", y el `when` de `ProblemHandler`
que agrega sus propiedades es exhaustivo (un error nuevo sin traducción no compila). `ProblemDetail` (RFC 9457) da un
cuerpo estándar `application/problem+json` con `type`, `title`, `status`, `detail` y propiedades propias (`available`,
`limit`). Los errores de validación sobrescriben `handleMethodArgumentNotValid` para devolver **todos** los campos
inválidos en `errors`, no solo el primero (prueba `an invalid request returns 400 with every field error`). Un error de
dominio es 422 (Spring 7 lo llama `UNPROCESSABLE_CONTENT`); uno de la petición, 400. → [Error responses en Spring
MVC][problem], [RFC 9457][rfc9457]

[↑ Volver al índice](#índice)

### 8. Probar con el DSL de Kotlin de MockMvc

`mvc.post("/transfers") { contentType = …; content = … }.andExpect { status { isCreated() }; jsonPath("$.entryId") {
value(1) } }`: el DSL de Kotlin de MockMvc reemplaza la cadena de `perform(...).andExpect(...)` de Java. `BootTest`
arranca el contexto completo (`@SpringBootTest` + `@AutoConfigureMockMvc`) y lo reinicia después de cada prueba
(`@DirtiesContext`) porque el ledger en memoria guarda estado. Los *slices* y SpringMockK son la lección
`springtesting`. → [Spring Boot: Kotlin support][boot-kotlin]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 09-spring :boot:bootRun                      # puerto 8080
curl -s -X POST localhost:8080/transfers -H 'Content-Type: application/json' \
  -d '{"from":"ACC-00001234-82","to":"ACC-00005678-39","amount":100.00,"currency":"USD"}'
./gradlew -p 09-spring :boot:test
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `build.gradle.kts` de `09-spring` y de `boot`: el BOM, los plugins y los starters de Boot 4.
2. `BankApp.kt`, `BankProperties.kt` y `application.yml` (con la comilla de `max-transfer`).
3. `TransferController.kt` (con `TransferRequest`), `TransferService.kt` e `InMemoryLedger` en `Ledger.kt`.
4. `BankException.kt` y `ProblemHandler.kt`.
5. `BootTest.kt`: el DSL de MockMvc y las tres mediciones (YAML, `@field:`, Jackson).

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `BankApp.kt` | `runApplication`, escaneo de propiedades | `BankApp`, `main` | `BootTest` (arranca el contexto) |
| `BankProperties.kt` | `@ConfigurationProperties` por constructor, validadas | `BankProperties`, `SeedAccount` | `BootTest` (`configuration properties are bound …`, `the limit comes from configuration properties`, `an unquoted decimal in YAML …`) |
| `Ledger.kt` | El ledger en memoria (el puerto de `springdata`) | `Account`, `Entry`, `InMemoryLedger` | `BootTest` (`a valid transfer returns 201 …`) |
| `TransferService.kt` | Inyección por constructor y proxy por `@Validated` | `TransferCommand`, `TransferService` | `BootTest` (`the service is an open CGLIB proxy …`) |
| `TransferController.kt` | La API REST y la petición validada con `@field:` | `TransferRequest`, `TransferResponse`, `TransferController`, `UnsupportedCurrency` | `BootTest` (`an invalid request returns 400 …`, `an unknown account is a 404 …`, `without a use-site target …`, `without the Kotlin module …`) |
| `BankException.kt`, `ProblemHandler.kt` | Errores de dominio sellados a `ProblemDetail` | `BankException`, `ProblemHandler` | `BootTest` (`insufficient funds is a 422 …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Spring Boot: Kotlin support][boot-kotlin] y [Spring Framework: Kotlin][fw-kotlin] (incluido el DSL de MockMvc).
- [All-open compiler plugin][all-open]: qué abre `kotlin-spring`.
- [Annotation use-site targets][annotations] (con las reglas por defecto) y [What's new in Kotlin 2.4.0][whatsnew24].
- [Type-safe configuration properties][external-config] y [Error responses en Spring MVC][problem].
- [RFC 9457: Problem Details for HTTP APIs][rfc9457].

**Lecturas**

- [Create a Spring Boot project with Kotlin][kotlin-spring-tutorial] (kotlinlang.org): el tutorial oficial, para
  comparar con esta lección.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas; 40 ejercicios más el ⚡ (6 🎤; B6, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de B6 (la API se porta a Boot 2.7 en `21 · boot27`).

[boot-kotlin]: https://docs.spring.io/spring-boot/reference/features/kotlin.html
[fw-kotlin]: https://docs.spring.io/spring-framework/reference/languages/kotlin.html
[all-open]: https://kotlinlang.org/docs/all-open-plugin.html
[annotations]: https://kotlinlang.org/docs/annotations.html#annotation-use-site-targets
[whatsnew24]: https://kotlinlang.org/docs/whatsnew24.html
[external-config]: https://docs.spring.io/spring-boot/reference/features/external-config.html
[problem]: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html
[rfc9457]: https://www.rfc-editor.org/rfc/rfc9457
[kotlin-spring-tutorial]: https://kotlinlang.org/docs/jvm-get-started-spring-boot.html

[↑ Volver al índice](#índice)
