# Ejercicios: pruebas de Ktor (`testApplication`, `MockEngine`, WebSockets)

<!-- toc -->
## Índice

- [Ejercicios: pruebas de Ktor (`testApplication`, `MockEngine`, WebSockets)](#ejercicios-pruebas-de-ktor-testapplication-mockengine-websockets)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `ktortesting` (sección `10-ktor`) · **Dónde se resuelven:** `src/test/kotlin/.../ktortesting/practice/ExNN<Nombre>Test.kt`
> (y lo que haga falta en `ktortesting/practice/`) · **Correr:** `./gradlew -p 10-ktor test --tests '*.ktortesting.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Prueba el servidor de `server` y el
> cliente de `client` sin red: `testApplication { application { marketModule(hub) } }` y su `client` (o el cliente real
> con `client.engine`, como `ContractTest`), y `MockEngine` para el cliente solo. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo pruebas un servidor Ktor sin abrir un puerto?** Con pruebas.
- Firma: la misma petición con `testApplication` y contra un servidor real en un puerto aleatorio, midiendo el tiempo
- Casos: los dos responden igual; `testApplication` es más rápido. Responde en un comentario: el cliente de la prueba
  habla con el módulo en memoria.

**02 🟢 El `client` por defecto.** Sin JSON.
- Firma: una prueba que lee `/quotes/ACME` con `client` (sin `ContentNegotiation`) y otra con `createClient { install(ContentNegotiation) { json() } }`
- Casos: texto en la primera, `Quote` en la segunda (la trampa de `ContractTest`).

**03 🟢 Varias aplicaciones de prueba.** Un `PriceHub` por prueba.
- Firma: dos pruebas que publican precios distintos en su propio `PriceHub`
- Casos: no se pisan; comenta por qué el módulo recibe el hub por parámetro.

**04 🟢 `MockEngine` con varias rutas.** Respuestas por URL.
- Firma: un `MockEngine` que responde distinto según `request.url.encodedPath`
- Casos: `/quotes/ACME` y `/quotes/NUBE` con sus precios; otra ruta, 404.

**05 🟢 Lo que pidió el cliente.** `requestHistory`.
- Firma: una prueba que revisa `engine.requestHistory` (método, URL, cabeceras, cuerpo)
- Casos: el POST de transferencia lleva su JSON y su clave.

**06 🟢 Probar `StatusPages`.** Todos los errores.
- Firma: una prueba por cada `ApiError` del servidor
- Casos: estado y cuerpo de cada uno.

**07 🟢 🎤 `MockEngine` frente a WireMock.** Una respuesta.
- Firma: el mismo caso del cliente con `MockEngine` y con un servidor de juguete en `testApplication`
- Casos: los dos pasan. Responde en un comentario: `MockEngine` reemplaza la red dentro del cliente (rápido, sin puertos);
  WireMock es un servidor HTTP aparte (prueba también la capa de red y sirve para cualquier cliente).

**08 🟢 JWT en las pruebas.** Tokens de prueba.
- Firma: un helper que arma tokens con distintos roles y expiraciones con `JwtSettings`
- Casos: un token vencido da 401 (agrega `withExpiresAt` al emisor de prueba).

**09 🟢 Un WebSocket en `testApplication`.** Cerrarlo bien.
- Firma: una sesión que recibe un mensaje y sale del bloque `webSocket { }`
- Casos: la prueba termina; comenta qué pasa si la sesión no se cierra (la prueba cuelga).

**10 🟢 `subscribers` como observable.** Lo que mide la lección.
- Firma: una prueba que comprueba `hub.subscribers` antes, durante y después de una sesión
- Casos: 0, 1, 0.

**11 🟢 Pruebas del modelo.** La serialización.
- Firma: ida y vuelta de cada clase de `cases` con `Json.encodeToString`/`decodeFromString`
- Casos: `MarketMessage` sellado lleva su discriminador (anota el campo `type`).

**12 🟢 Tiempo de la suite.** Medido.
- Firma: corre `./gradlew -p 10-ktor test` y anota el tiempo de cada clase (el informe de Gradle)
- Casos: la suite completa en pocos segundos; comenta qué prueba es la más lenta y por qué.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo pruebas un WebSocket?** Con un caso completo.
- Firma: dos clientes WebSocket en la misma `testApplication`, suscritos a tickers distintos
- Casos: cada uno recibe solo lo suyo. Responde en un comentario (sesión dentro de `testApplication`, publicar después de
  suscribir, cerrar siempre).

**14 🟡 Configuración de prueba.** `environment`.
- Firma: el módulo leyendo el secreto JWT de `environment.config` y la prueba con `MapApplicationConfig`
- Casos: un token firmado con otro secreto da 401.

**15 🟡 Tiempo real en `testApplication`.** La trampa.
- Firma: una ruta con `delay(1_000)` y una prueba que la llama
- Casos: la prueba tarda un segundo real (mídelo); propone cómo inyectar la espera para que la prueba no espere.

**16 🟡 `MockEngine` con demora.** Probar *timeouts*.
- Firma: un `MockEngine` que tarda más que el tiempo límite del cliente
- Casos: `HttpRequestTimeoutException` antes del tiempo del motor.

**17 🟡 Contrato en las dos direcciones.** Un campo renombrado.
- Firma: renombra `price` a `last` en una copia del modelo del servidor y corre las pruebas del cliente contra ese
  servidor
- Casos: falla del lado del cliente (`JsonConvertException`); con `ignoreUnknownKeys`, no falla pero el dato se pierde:
  explica por qué eso es peor.

**18 🟡 Clientes concurrentes.** En memoria.
- Firma: 100 peticiones concurrentes (`async`) al módulo en `testApplication`
- Casos: todas responden; el `PriceHub` es seguro para hilos.

**19 🟡 El plugin propio.** Probarlo aislado.
- Firma: el `RequestCounter` del 07 de `server` probado en una aplicación mínima (solo el plugin y una ruta)
- Casos: el contador cuenta; comenta por qué conviene probar plugins sin el módulo entero.

**20 🟡 🎤 ¿Qué no cubre `MockEngine`?** Medido.
- Firma: un error real del servidor (por ejemplo, un `StatusPages` mal configurado) que la prueba con `MockEngine` no ve y
  la de `testApplication` sí
- Casos: las dos pruebas, una verde y una roja. Responde en un comentario.

**21 🟡 Pruebas parametrizadas.** Todos los tickers.
- Firma: `@ParameterizedTest` con los cinco tickers contra `/quotes/{ticker}`
- Casos: los cinco responden su precio.

**22 🟡 Pruebas de propiedad.** El `PriceHub`.
- Firma: para secuencias de ticks aleatorias (con semilla), el último precio publicado es el que devuelve `quote`
- Casos: 100 secuencias; documenta la semilla que falla si alguna falla.

**23 🟡 Una prueba de carga mínima.** En memoria.
- Firma: 10 000 peticiones al módulo en `testApplication` y el tiempo total
- Casos: anota el resultado y por qué no mide la red.

**24 🟡 Logs en las pruebas.** Capturarlos.
- Firma: capturar la salida de `CallLogging` (si lo instalaste) en una prueba
- Casos: la línea de la petición aparece.

**25 🟡 Pruebas del `main`.** Sin levantarlo.
- Firma: separa la construcción del servidor (`embeddedServer(...)`) en una función que la prueba arranca en un puerto
  aleatorio y detiene
- Casos: responde y se detiene sin dejar hilos.

**26 🟡 Orden de las pruebas.** Independencia.
- Firma: corre la suite en orden aleatorio (`junit.jupiter.testmethod.order.default=…Random`)
- Casos: todo pasa; si algo falla, encuentra el estado compartido.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cómo garantizas que servidor y cliente no se separen?** Un contrato.
- Firma: un módulo de pruebas de contrato que corre las mismas expectativas contra el servidor (como servidor) y contra el
  cliente (con `MockEngine` armado desde las mismas expectativas)
- Casos: cambiar el servidor o el cliente sin el otro hace fallar una de las dos. Responde en un comentario.

**28 🟠 WebSocket con cliente lento en la prueba.** Medido.
- Firma: un cliente que lee un mensaje cada 50 ms y un publicador de 100 ticks
- Casos: el lento recibe menos (pierde los viejos); otro rápido recibe todos.

**29 🟠 Cancelar desde el servidor.** Cerrar la sesión.
- Firma: una ruta WebSocket que cierra la sesión con un motivo después de N mensajes
- Casos: el cliente recibe el cierre con el motivo; `subscribers` vuelve a 0.

**30 🟠 Pruebas de tiempo virtual con Ktor.** Lo que se puede.
- Firma: el `PriceHub` y un publicador con `delay` probados con `runTest` (sin `testApplication`) y la parte HTTP con
  `testApplication`
- Casos: la parte con tiempo virtual no espera; explica por qué no se mezcla con `testApplication`.

**31 🟠 Un doble de prueba del `PriceHub`.** Para el cliente WebSocket.
- Firma: un servidor de prueba mínimo (`testApplication` con una ruta WebSocket que manda mensajes fijos) para probar el
  cliente WebSocket del 21 de `client`
- Casos: el cliente recibe los mensajes fijos en orden.

**32 🟠 Pruebas de seguridad.** Tokens manipulados.
- Firma: un token con la firma alterada, uno con otro emisor y uno sin rol
- Casos: los tres dan 401.

**33 🟠 🎤 ¿Qué pondrías en la pirámide de pruebas de un servicio Ktor?** Con ejemplos.
- Firma: una prueba por nivel: unidad (`PriceHub`), módulo (`testApplication`), cliente (`MockEngine`), contrato (los
  dos juntos) y de extremo a extremo (puerto real)
- Casos: las cinco pasan. Responde en un comentario cuántas de cada una.

**34 🟠 Fallos del motor del cliente.** Inyectados.
- Firma: un `MockEngine` que lanza `IOException` en la primera llamada
- Casos: el cliente reintenta (si corresponde) y luego responde.

**35 🟠 Pruebas con Testcontainers.** Un servicio real.
- Firma: el servidor persistiendo reglas (32 de `server`) en PostgreSQL de Testcontainers
- Casos: el contrato pasa con la base real; sin Docker, SKIPPED.

**36 🟠 Cobertura.** Qué no se probó.
- Firma: Kover (si lo agregas: anótalo en `docs/Versions.md`, se ve en `08 · quality`) sobre `10-ktor`
- Casos: el porcentaje por paquete; agrega pruebas para la rama que falte.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un servidor falso a partir del contrato.** Generado.
- Firma: un `MockEngine` armado automáticamente desde una lista de pares petición-respuesta grabados contra el servidor
  real
- Casos: el cliente pasa igual contra el falso y contra el real.

**38 🔴 Caos en las pruebas.** Red inestable.
- Firma: un plugin de cliente de prueba que agrega latencia y fallas aleatorias (con semilla) entre el cliente y el
  servidor en `testApplication`
- Casos: el cliente resistente (⚡ de `client`) sigue funcionando; anota las fallas inyectadas.

**39 🔴 Pruebas de compatibilidad de versiones.** Dos versiones del modelo.
- Firma: un cliente con el modelo v1 contra un servidor con el modelo v2 (un campo nuevo opcional) y al revés
- Casos: qué combinación funciona y con qué configuración de `Json` (`ignoreUnknownKeys`, `explicitNulls`).

**40 🔴 Toda la sección sin red en menos de 5 s.** Optimizar.
- Firma: reorganiza las pruebas de `10-ktor` (sin esperas reales, aplicaciones compartidas donde se pueda) para que la
  suite tarde menos de 5 s
- Casos: el antes y el después medidos.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Contrato servidor-cliente.** El servidor de `server` y el cliente de `client` probados juntos en
`testApplication`, con el modelo serializable compartido.
- Firma: `ktortesting/practice/Ex41ContractTest.kt` con el cliente real sobre `client.engine` contra el módulo real, y las
  rutas REST y el WebSocket cubiertos
- Reglas: sin red ni puertos; el modelo de `cases` es el único contrato; una prueba que rompe el contrato a propósito (un
  campo renombrado) y comprueba que falla en los dos lados.
- **Se verifica con:** la suite completa sin red ni puertos, en menos de unos segundos, y una prueba que rompe el contrato
  a propósito (un campo renombrado) y falla en los dos lados.

[↑ Volver al índice](#índice)
