# Ejercicios: Spring Boot desde Kotlin (`kotlin-spring`, inyección por constructor, `@ConfigurationProperties`, validación)

<!-- toc -->
## Índice

- [Ejercicios: Spring Boot desde Kotlin (`kotlin-spring`, inyección por constructor, `@ConfigurationProperties`, validación)](#ejercicios-spring-boot-desde-kotlin-kotlin-spring-inyección-por-constructor-configurationproperties-validación)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `boot` (módulo `09-spring/boot`) · **Dónde se resuelven:** `boot/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../boot/practice/ExNN<Nombre>Test.kt`, dentro del módulo · **Correr:**
> `./gradlew -p 09-spring :boot:test --tests '*.boot.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa la API de la lección
> (`BankApp`, `BankProperties`, `InMemoryLedger`, `TransferService`, `TransferController`, `TransferRequest`,
> `BankException`, `ProblemHandler`) y prueba con el DSL de Kotlin de MockMvc (`mvc.post("/…") { … }.andExpect { … }`),
> como `BootTest`. Las cuentas son las de `application.yml` (inventadas). Spring Boot 4.2 (Spring 7.1) con el BOM de
> Boot. Lo que mida algo del compilador se mide, no se copia (`kotlinc` de SDKMAN). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué existe `kotlin-spring`?** Con una prueba.
- Firma: una prueba que comprueba que `TransferService` no es `final` y que el bean es un proxy CGLIB, y una clase
  propia sin anotaciones de Spring que sí es `final`
- Casos: los tres resultados. Responde en un comentario: las clases de Kotlin son `final` por defecto; Spring crea
  proxies por subclase (CGLIB) para `@Transactional`, `@Validated`, `@Async`, `@Cacheable`; el plugin abre las clases
  anotadas con esas anotaciones (y con `@Component` y derivadas).

**02 🟢 `runApplication`.** Leerla.
- Firma: un comentario que explica la firma de `runApplication<T>(vararg args)` (`inline` + `reified`) y su
  equivalente en Java
- Casos: una prueba que arranca la app con `runApplication<BankApp>("--server.port=0")` y la cierra.

**03 🟢 Una propiedad nueva.** `bank.min-transfer`.
- Firma: agrega `minTransfer` a `BankProperties` (con defecto) y úsala en `TransferService`
- Casos: un monto por debajo da 422 con su tipo; la prueba sobrescribe la propiedad con `@SpringBootTest(properties = …)`.

**04 🟢 Inyección por constructor.** Sin `@Autowired`.
- Firma: un bean nuevo `FeeCalculator` inyectado en `TransferService` por constructor
- Casos: la comisión aparece en la respuesta; comenta por qué no hace falta `@Autowired` con un solo constructor.

**05 🟢 `@field:` en cada anotación.** Un campo nuevo validado.
- Firma: `description` en `TransferRequest` con `@field:Size(max = 140)`
- Casos: 141 caracteres → 400 con el campo en `errors`.

**06 🟢 YAML que pierde la escala.** Medido.
- Firma: una prueba con `YamlPropertySourceLoader` para `0.10`, `"0.10"`, `1e3` y `1000`
- Casos: el tipo y el valor de cada uno; explica por qué `max-transfer` va entre comillas en `application.yml`.

**07 🟢 🎤 ¿Cómo se valida un `data class` con Bean Validation?** Con pruebas.
- Firma: tres versiones de una clase con `@NotBlank`: sin destino, con `@field:` y con `@get:`
- Casos: cuántas violaciones da cada una con el `Validator` de Spring. Responde en un comentario: Hibernate Validator
  mira campos y getters; en Kotlin la anotación del constructor va donde diga el *use-site target*, y su valor por
  defecto **cambió en 2.4** (antes solo el parámetro: ver la prueba `without a use-site target …`).

**08 🟢 `ProblemDetail`.** Un error nuevo.
- Firma: `BankException.AccountFrozen` con 423 (o 422) y su traducción en `ProblemHandler`
- Casos: el `when` de `ProblemHandler` no compila hasta que agregas la rama (compruébalo); después, el estado y el tipo.

**09 🟢 `GET /accounts/{id}`.** Un campo calculado.
- Firma: `AccountView` con `balance` y `available` (saldo menos retenciones, inventa una regla) devuelto por el
  controlador
- Casos: los dos campos en el JSON.

**10 🟢 Jackson y los valores por defecto.** Con y sin el módulo.
- Firma: `data class TransferDefaults(val currency: String = "USD", val note: String? = null)` leída con y sin
  `jackson-module-kotlin`
- Casos: con el módulo, el defecto; sin él, falla o `null` (anota qué pasa y por qué).

**11 🟢 `-java-parameters`.** Lo que pone el plugin de Boot.
- Firma: una prueba que lee `Parameter.isNamePresent` de un constructor de la lección
- Casos: `true`; explica qué opción del compilador lo produce y quién la agrega (el plugin de Spring Boot).

**12 🟢 Perfil de pruebas.** `application-test.yml`.
- Firma: un perfil `test` con otro `max-transfer` y una prueba con `@ActiveProfiles("test")`
- Casos: el límite del perfil se aplica.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 Inyección por constructor en Kotlin.** Frente a Java.
- Firma: el mismo servicio con inyección por campo (`@Autowired lateinit var`) y por constructor
- Casos: con campo, una prueba unitaria sin Spring falla con `UninitializedPropertyAccessException`; con constructor, se
  instancia a mano. Responde en un comentario por qué el constructor es la forma idiomática (inmutable, probable sin
  contenedor).

**14 🟡 `lateinit` con `@Value`.** La falla tardía.
- Firma: un bean con `@Value("\${bank.no-existe}") lateinit var x: String`
- Casos: el contexto no arranca (copia el error); con valor por defecto (`${bank.no-existe:abc}`), sí. Compara con una
  propiedad de `BankProperties` que falta.

**15 🟡 `@Validated` en `BankProperties`.** Falla al arrancar.
- Firma: una prueba con `max-transfer: "0"` (por debajo de `@DecimalMin`)
- Casos: el contexto no arranca (`ApplicationContextRunner` o `SpringApplication` en la prueba); copia el mensaje.

**16 🟡 Validación que acumula errores.** En el servicio.
- Firma: `TransferService.validate(command): List<String>` que junta todas las reglas de negocio (misma cuenta, límite,
  moneda) en vez de lanzar la primera
- Casos: una transferencia con tres errores devuelve los tres; el controlador los devuelve en un 422.

**17 🟡 Validación de métodos.** `@Validated` en el servicio.
- Firma: `fun transfer(@Valid command: TransferCommand)` con anotaciones en `TransferCommand`
- Casos: llamar al servicio con un comando inválido lanza `ConstraintViolationException` (o
  `MethodValidationException`, anota cuál en Spring 7); explica por qué necesita el proxy.

**18 🟡 Un validador propio.** `@ValidAccount`.
- Firma: una anotación con su `ConstraintValidator` que comprueba el dígito de control del número de cuenta (inventa la
  regla: suma de dígitos módulo 97)
- Casos: válida e inválida; el mensaje sale en `errors`.

**19 🟡 Nulabilidad de las APIs de Spring.** JSpecify.
- Firma: una llamada a una API de Spring 7 anotada con JSpecify que devuelve `@Nullable` (por ejemplo,
  `Environment.getProperty`) usada como no nula
- Casos: copia el error de compilación de Kotlin 2.4 (lección `01 · interop`); arréglalo con `?:` o `getRequiredProperty`.

**20 🟡 🎤 ¿Qué pasa con `@Transactional` en una clase `final`?** Medido.
- Firma: un bean sin anotación de Spring que lo abra, con un método `@Transactional`, en un módulo de prueba sin
  `kotlin-spring` (o con `@Component` quitado y registrado con `@Bean`)
- Casos: copia lo que pasa (error al crear el proxy o anotación ignorada); responde en un comentario con lo medido.

**21 🟡 Errores de Jackson como `ProblemDetail`.** JSON mal formado.
- Firma: un `@ExceptionHandler` (o el de `ResponseEntityExceptionHandler`) para `HttpMessageNotReadableException`
- Casos: `{"amount": "abc"}` → 400 con un `title` propio y el campo que falló.

**22 🟡 `@ConfigurationProperties` anidadas.** Límites por moneda.
- Firma: `bank.limits.USD: "5000.00"`, `bank.limits.EUR: "4000.00"` como `Map<String, BigDecimal>`
- Casos: una transferencia en EUR de 4500 da 422; en USD, 201.

**23 🟡 Cuentas en la configuración.** Validadas.
- Firma: `@field:Pattern` en `SeedAccount.id` y `@Valid` en la lista
- Casos: una cuenta mal escrita en un perfil de prueba impide el arranque.

**24 🟡 Un `@Bean` en vez de `@Component`.** Configuración explícita.
- Firma: una clase `@Configuration` que crea un `Clock` como bean y lo inyecta en el servicio
- Casos: en la prueba, un `Clock` fijo (`@TestConfiguration` o `@Primary`) da una fecha de asiento predecible.

**25 🟡 Logs estructurados.** Boot 4.
- Firma: `logging.structured.format.console: ecs` (o `logstash`) en un perfil y un log en `TransferService`
- Casos: la salida capturada (`OutputCaptureExtension`) es JSON con el campo del mensaje.

**26 🟡 `GET` con parámetros.** Movimientos paginados.
- Firma: `GET /accounts/{id}/entries?page=0&size=10` con `@RequestParam` y valores por defecto de Kotlin
- Casos: sin parámetros usa los defectos; `size=1000` da 400 (con `@Max`).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Qué diferencia hay entre `@Component` en una clase y un `@Bean`?** Con pruebas.
- Firma: el mismo bean registrado de las dos formas, con un método `@Validated`
- Casos: los dos son proxies; explica cuándo usarías cada uno (clases tuyas frente a clases de terceros) y qué cambia con
  `kotlin-spring`.

**28 🟠 Concurrencia en el ledger.** 1 000 transferencias.
- Firma: 1 000 `POST /transfers` concurrentes (un `ExecutorService` contra `MockMvc`) entre dos cuentas
- Casos: la suma de saldos se conserva; quita `@Synchronized` en una copia y muestra que se rompe.

**29 🟠 La API como contrato.** Pruebas que no conocen la implementación.
- Firma: una clase abstracta `TransferApiContract` con las pruebas HTTP de `BootTest` y una subclase que la corre contra
  la app
- Casos: las mismas pruebas pasan; es la base del contrato que reusan `21 · boot27`, `migration16` y `13-spring-api`.

**30 🟠 Versionado de la API.** `/v1` y `/v2`.
- Firma: `POST /v2/transfers` que acepta `amount` como texto con moneda (`"100.00 USD"`) y convive con la v1
- Casos: las dos funcionan; la v1 no cambia (sus pruebas siguen verdes).

**31 🟠 Arranque más rápido.** Medido.
- Firma: el tiempo de arranque del contexto de `BootTest` con y sin `spring.main.lazy-initialization=true`
- Casos: anota los tiempos; explica qué se pierde con la inicialización perezosa (errores tardíos).

**32 🟠 Un `HandlerMethodArgumentResolver`.** La cuenta del usuario.
- Firma: un parámetro `CurrentAccount` resuelto desde una cabecera `X-Account`
- Casos: sin cabecera, 401 (o 400); con cabecera, el controlador la recibe tipada.

**33 🟠 🎤 ¿Dónde se rompe la nulabilidad entre Kotlin y Spring?** Medido.
- Firma: tres casos: un `@RequestParam` no nulo que no viene, un campo no nulo en un JSON que lo omite y una propiedad
  de configuración no nula que falta
- Casos: el error de cada uno (400, 400, fallo al arrancar); responde en un comentario qué parte lo detecta (Spring,
  Jackson con el módulo de Kotlin, el enlace de propiedades).

**34 🟠 Idempotencia por cabecera, primera parte.** Sin persistencia.
- Firma: un filtro o *interceptor* que guarda la respuesta por `Idempotency-Key` en un mapa
- Casos: la misma clave devuelve la misma respuesta (estado y cuerpo) sin repetir el asiento. Ensayo del ⚡.

**35 🟠 `ProblemDetail` con `instance` y trazas.** Correlación.
- Firma: un filtro que asigna un `traceId` a cada petición (MDC) y lo agrega a cada `ProblemDetail`
- Casos: el `traceId` del error coincide con el del log capturado.

**36 🟠 Pruebas sin Spring.** El dominio solo.
- Firma: pruebas de `TransferService` e `InMemoryLedger` instanciados a mano (sin contexto)
- Casos: las mismas reglas que `BootTest` en milisegundos; comenta qué no cubren (validación, HTTP, proxies).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un *starter* propio.** Autoconfiguración.
- Firma: un módulo `bank-starter` (subproyecto nuevo en `09-spring`) con una autoconfiguración que registra el ledger y
  sus propiedades si no hay otro bean (`@ConditionalOnMissingBean`)
- Casos: la app de la lección funciona solo con la dependencia; si la app define su propio ledger, gana el suyo.

**38 🔴 Native image o AOT.** Medido.
- Firma: el procesamiento AOT de Spring (`processAot`) sobre el módulo, y la lista de *hints* que necesita Kotlin
- Casos: la tarea corre; anota qué reflexión necesitó (`kotlin-reflect`, data classes). Si haces la imagen nativa,
  mide arranque y memoria.

**39 🔴 La misma API con hilos virtuales.** `spring.threads.virtual.enabled`.
- Firma: la app con hilos virtuales y una prueba que comprueba que el controlador corre en uno
  (`Thread.currentThread().isVirtual`)
- Casos: con la propiedad, `true`; sin ella, `false`. Comenta qué gana MVC con hilos virtuales (`09 · webflux`).

**40 🔴 Un error sin `ProblemDetail`.** Todos los caminos.
- Firma: una prueba por cada camino de error de la app (404 de ruta, 405, 415, JSON roto, validación, dominio, error
  inesperado) que comprueba que **todos** responden `application/problem+json`
- Casos: los siete; arregla los que no (por ejemplo, `spring.mvc.problemdetails.enabled`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ API de transferencias con idempotencia.** `POST /transfers` con cabecera `Idempotency-Key`, validación que
acumula errores y errores de dominio a HTTP.
- Firma: `boot/practice/Ex41Idempotency.kt` (el mecanismo de idempotencia: filtro, *interceptor* o en el servicio) y
  `Ex41IdempotencyTest.kt` con MockMvc
- Reglas: la clave es obligatoria (400 sin ella); la misma clave con el mismo cuerpo devuelve la misma respuesta sin
  duplicar el asiento; la misma clave con otro cuerpo da 422; todo error sale como `ProblemDetail`.
- **Se verifica con:** pruebas MockMvc de que la misma clave devuelve la misma respuesta sin duplicar el asiento, de que
  una solicitud inválida devuelve todos sus errores en un 400, y de que sin fondos da 422 con `ProblemDetail`.

[↑ Volver al índice](#índice)
