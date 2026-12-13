# Ejercicios: probar Spring desde Kotlin (MockMvc DSL, `RestTestClient`, SpringMockK, slices, Testcontainers)

<!-- toc -->
## Índice

- [Ejercicios: probar Spring desde Kotlin (MockMvc DSL, `RestTestClient`, SpringMockK, slices, Testcontainers)](#ejercicios-probar-spring-desde-kotlin-mockmvc-dsl-resttestclient-springmockk-slices-testcontainers)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `springtesting` (módulo `09-spring/springtesting`, solo pruebas: prueba las apps de `boot` y `springdata`) ·
> **Dónde se resuelven:** `src/test/kotlin/.../springtesting/practice/ExNN<Nombre>Test.kt` (app de `boot`) o
> `src/dataTest/kotlin/.../springtesting/practice/ExNN<Nombre>Test.kt` (app de `springdata`) · **Correr:**
> `./gradlew -p 09-spring :springtesting:test --tests '*.practice.*'` (y `:springtesting:dataTest` para la otra suite)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Las dos suites existen porque las dos apps juntas en un classpath se pisan (ver el `build.gradle.kts` del módulo).
> Cada prueba dice su configuración (`@ContextConfiguration` o `classes = […]`), porque las apps están en otros
> paquetes. Usa SpringMockK (`@MockkBean`, `every`, `verify`), el DSL de Kotlin de MockMvc, `RestTestClient` con
> `expectBody<T>()` y Testcontainers con `@ServiceConnection` (sin Docker, SKIPPED). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es un *slice* y cuándo lo usas?** Con pruebas.
- Firma: la misma prueba del controlador con `@WebMvcTest` y con `@SpringBootTest`, midiendo el tiempo de arranque y la
  cantidad de beans (`context.beanDefinitionCount`)
- Casos: el slice carga muchos menos beans. Responde en un comentario: un slice carga una capa (web, JPA, JSON…) y
  mockea el resto; es rápido y aísla la capa.

**02 🟢 El DSL de MockMvc.** Leerlo.
- Firma: la misma petición escrita con el DSL de Kotlin y con la API de Java (`perform(post(...)).andExpect(status().isCreated())`)
- Casos: las dos pasan; comenta qué gana el DSL.

**03 🟢 `@MockkBean` con respuesta.** Una cuenta.
- Firma: `GET /accounts/{id}` en un `@WebMvcTest(TransferController::class)` con el servicio mockeado
- Casos: el mock devuelve una cuenta y el JSON la refleja; `verify` del id pedido.

**04 🟢 `@MockkBean` que lanza.** 404.
- Firma: el mismo endpoint con el mock lanzando `BankException.AccountNotFound`
- Casos: 404 con `ProblemDetail`; el `ProblemHandler` real corre en el slice.

**05 🟢 `RestTestClient` y `expectBody<T>()`.** Tipado.
- Firma: una prueba de `GET /accounts/{id}` con `RestTestClient.bindTo(mvc)` y `expectBody<Account>()`
- Casos: el saldo como `BigDecimal`; comenta qué hace `reified` aquí.

**06 🟢 `jsonPath` en el DSL.** Varios campos.
- Firma: una respuesta de error con `jsonPath` para `type`, `title`, `status` y una propiedad propia
- Casos: los cuatro.

**07 🟢 🎤 MockK frente a Mockito en Spring.** Una respuesta con pruebas.
- Firma: la misma prueba con `@MockkBean` y con `@MockitoBean` (Mockito viene en `spring-boot-starter-test`)
- Casos: las dos pasan; comenta qué gana MockK en Kotlin (`every { }` con funciones de extensión, `suspend`, clases
  `final` sin configuración).

**08 🟢 `@SpykBean`.** Un espía.
- Firma: `@SpykBean` sobre `InMemoryLedger` en una prueba completa y `verify` de una llamada real
- Casos: la transferencia ocurre (es el bean real) y se verifica que se llamó.

**09 🟢 `@DirtiesContext`.** El costo.
- Firma: dos clases de prueba iguales, una con `@DirtiesContext` y otra sin
- Casos: mide cuántas veces arranca el contexto (con un `ApplicationListener<ContextRefreshedEvent>` que cuente).

**10 🟢 `@TestPropertySource`.** Cambiar el límite.
- Firma: una prueba completa con `bank.max-transfer=10.00`
- Casos: 100.00 da 422; comenta qué hace esto con la caché de contextos.

**11 🟢 El slice de datos.** Rollback.
- Firma: en `dataTest`, dos pruebas que insertan la misma cuenta
- Casos: las dos pasan (cada una se revierte); con `@Commit` en la primera, la segunda falla.

**12 🟢 `@ServiceConnection`.** Lo que arma.
- Firma: en `dataTest`, una prueba que lee la URL del `DataSource` del contexto
- Casos: apunta al puerto del contenedor, no a `localhost:25432`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Por qué tu suite de Spring tarda minutos?** Medido.
- Firma: cinco clases de prueba con combinaciones distintas de `@MockkBean` y la cuenta de contextos arrancados (como
  `ContextCacheTest`)
- Casos: cinco contextos; reorganízalas en una configuración común y comprueba que queda uno. Responde en un comentario
  con las causas típicas (mocks distintos, propiedades distintas, `@DirtiesContext`).

**14 🟡 Un `@TestConfiguration`.** Un `Clock` fijo.
- Firma: un `@TestConfiguration` que define un bean de prueba (por ejemplo, un `Clock` o un ledger con otra semilla) y
  su uso con `@Import`
- Casos: el bean de prueba reemplaza al real; comenta `spring.main.allow-bean-definition-overriding`.

**15 🟡 `@JsonTest`.** El slice de JSON.
- Firma: un `@JsonTest` con `JacksonTester<TransferResponse>`
- Casos: serializar y deserializar; la escala del `BigDecimal` en el JSON.

**16 🟡 `ApplicationContextRunner`.** Sin arrancar la app.
- Firma: pruebas de `BankProperties` con `ApplicationContextRunner` y `withPropertyValues`
- Casos: válido arranca; inválido (`max-transfer: "0"`) falla al arrancar con el mensaje de la validación.

**17 🟡 Testcontainers reutilizables.** Más rápido en local.
- Firma: el contenedor de `dataTest` con `withReuse(true)` y la propiedad de Testcontainers que lo habilita
- Casos: la segunda corrida no arranca otro contenedor (mídelo); comenta por qué no se usa en CI.

**18 🟡 Un contenedor compartido.** Entre clases.
- Firma: una clase base abstracta con el contenedor en un `companion object` (como hacen las pruebas de la lección)
  heredada por dos clases de `dataTest`
- Casos: un solo contenedor para las dos (por el nombre del contenedor o el puerto).

**19 🟡 MockK con `coEvery`.** Un servicio `suspend`.
- Firma: un servicio con una función `suspend` (créalo en la prueba) mockeado con `coEvery`/`coVerify`
- Casos: el mock responde y se verifica. Ver `05 · mockk` cuando exista.

**20 🟡 🎤 ¿Qué pruebas pondrías en cada nivel?** Una pirámide con pruebas.
- Firma: para la transferencia, una prueba unitaria (sin Spring), una de slice web, una de slice de datos y una completa
- Casos: las cuatro pasan; responde en un comentario qué cubre cada una y cuántas de cada tipo tendrías.

**21 🟡 Pruebas de contrato del error.** Todos los `ProblemDetail`.
- Firma: una prueba parametrizada (`@ParameterizedTest`) con cada error de dominio y su estado esperado
- Casos: los cinco errores de `BankException`.

**22 🟡 `@WebMvcTest` sin `@ContextConfiguration`.** Lo que pasa.
- Firma: un `@WebMvcTest` en el paquete de las pruebas sin decir la configuración
- Casos: copia el error ("Unable to find a @SpringBootConfiguration"); explica cómo la busca Spring.

**23 🟡 El classpath mezclado.** Reproducirlo.
- Firma: una suite nueva con `:boot` y `:springdata` juntos y una prueba completa de `BankApp`
- Casos: copia el error del `DataSource`; arréglalo excluyendo la autoconfiguración y explica por qué las suites
  separadas son mejores.

**24 🟡 `OutputCaptureExtension`.** Logs en la prueba.
- Firma: una prueba que captura la salida y comprueba un log del servicio
- Casos: el log aparece; comenta por qué no se prueban logs salvo que sean contrato.

**25 🟡 Seguridad en las pruebas.** Preparación para `13-spring-api`.
- Firma: un controlador protegido (en una copia de la app con `spring-boot-starter-security`) probado con
  `@WithMockUser` y sin él
- Casos: 401 sin usuario, 201 con.

**26 🟡 Pruebas en paralelo.** JUnit.
- Firma: `junit.jupiter.execution.parallel.enabled=true` en `junit-platform.properties` de la suite `test`
- Casos: mide el tiempo; anota qué pruebas se pisan (el ledger en memoria compartido) y cómo lo arreglas.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Mockear o usar la base real?** Con datos.
- Firma: la misma lógica de transferencia probada con un repositorio mockeado y con Testcontainers
- Casos: la versión mockeada no detecta un error de SQL o de restricción que la real sí (provócalo). Responde en un
  comentario.

**28 🟠 Un contrato HTTP reutilizable.** Para `13-spring-api`.
- Firma: una clase abstracta con pruebas HTTP escritas con `RestTestClient` y una subclase que la corre contra `BankApp`
- Casos: las pruebas no conocen la implementación (solo HTTP). Base del contrato de `13-spring-api`.

**29 🟠 Testcontainers con Flyway.** Esquema real.
- Firma: en `dataTest`, la app de `springdata` con migraciones Flyway (en una copia) y `ddl-auto: validate`
- Casos: el contexto arranca con el esquema migrado; una migración rota hace fallar la prueba.

**30 🟠 Pruebas de rendimiento con JUnit.** Un presupuesto.
- Firma: una prueba que falla si 100 transferencias por HTTP simulado tardan más de un umbral
- Casos: anota el umbral elegido y por qué estas pruebas son frágiles en CI.

**31 🟠 `@MockkBean` con `relaxed`.** Y sus trampas.
- Firma: un `@MockkBean(relaxed = true)` del servicio y una prueba que olvida un `every`
- Casos: el mock devuelve valores por defecto y la prueba pasa por error; explica cuándo usar `relaxed`.

**32 🟠 Fixtures con Kotlin.** Constructores de datos de prueba.
- Firma: una función `transferRequest(from = …, amount = …)` con valores por defecto y `copy` para variantes
- Casos: diez pruebas que la usan; comenta por qué no hace falta un *builder* en Kotlin.

**33 🟠 🎤 ¿Cómo pruebas código que usa el reloj?** Sin `Thread.sleep`.
- Firma: un bean que depende de `Clock` y una prueba con un `Clock` mutable inyectado
- Casos: la prueba avanza el reloj sin esperar. Responde en un comentario (y compara con el tiempo virtual de
  `02-coroutines/testing`).

**34 🟠 Testcontainers con dos servicios.** PostgreSQL y otro.
- Firma: en `dataTest`, un segundo contenedor (por ejemplo, Valkey, `valkey/valkey:9.2.2-alpine`) con `@ServiceConnection`
- Casos: los dos arrancan; ensayo de `13-spring-api`.

**35 🟠 Mutaciones.** ¿Tus pruebas detectan errores?
- Firma: introduce a mano tres errores en una copia del servicio (cambiar `<` por `<=`, quitar una validación, invertir
  débito y crédito) y corre las pruebas
- Casos: anota cuáles detectan las pruebas de la lección; agrega las que falten.

**36 🟠 Pruebas de arquitectura.** Dependencias entre capas.
- Firma: una prueba (con reflexión o ArchUnit si lo agregas: anótalo en `docs/Versions.md`) que comprueba que los
  controladores no dependen de repositorios
- Casos: pasa en la lección; agrega una dependencia prohibida en una copia y comprueba que falla.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Una suite rápida.** Menos de 10 segundos.
- Firma: reorganiza las pruebas del módulo (configuraciones comunes, slices, contenedores compartidos) para que la suite
  `test` tarde menos de 10 s en caliente
- Casos: el antes y el después medidos; ninguna prueba perdida.

**38 🔴 Pruebas de contrato del consumidor.** Un cliente.
- Firma: un cliente HTTP de la API (con `RestClient`) probado contra un servidor falso que sigue el contrato, y el mismo
  contrato verificado contra la app real
- Casos: un cambio de la API que rompe el contrato hace fallar las dos.

**39 🔴 Caos en las pruebas.** Base lenta y caída.
- Firma: en `dataTest`, Toxiproxy (u otro proxy en Testcontainers) entre la app y PostgreSQL con latencia y corte
- Casos: con latencia, los tiempos de respuesta suben; con corte, la app devuelve un error controlado.

**40 🔴 Un *starter* de pruebas propio.** Reutilizable.
- Firma: una anotación `@BankTest` que combina `@SpringBootTest(classes = [BankApp::class])`, `@AutoConfigureMockMvc` y
  un `RestTestClient` como bean
- Casos: tres clases de prueba con solo `@BankTest` comparten contexto.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Pirámide de pruebas de la API.** Pruebas de unidad, *slices* y aplicación completa con Testcontainers para la API
de transferencias.
- Firma: `practice/Ex41Pyramid*Test.kt` en las dos suites: unidad del dominio sin Spring, slices web y de datos con
  SpringMockK, aplicación completa con Testcontainers, y un registro de los contextos creados y del tiempo de cada nivel
- Reglas: tres errores sembrados en una copia del código (una validación quitada, una consulta mal escrita y una
  propiedad de configuración inválida), cada uno atrapado por el nivel que corresponde y no por los demás.
- **Se verifica con:** la cantidad de contextos de Spring creados (registrada y acotada), el tiempo de cada nivel en una
  tabla, y tres errores sembrados (validación, consulta, configuración) que atrapa cada uno el nivel que corresponde.

[↑ Volver al índice](#índice)
