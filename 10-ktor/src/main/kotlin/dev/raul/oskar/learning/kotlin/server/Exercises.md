# Ejercicios: el servidor de Ktor (rutas, plugins, autenticación, WebSockets)

<!-- toc -->
## Índice

- [Ejercicios: el servidor de Ktor (rutas, plugins, autenticación, WebSockets)](#ejercicios-el-servidor-de-ktor-rutas-plugins-autenticación-websockets)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `server` (sección `10-ktor`) · **Dónde se resuelven:** `server/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../server/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 10-ktor test --tests '*.server.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa el servidor de la lección
> (`PriceHub`, `marketModule`, `JwtSettings`, `token`, `UnknownTicker`) y el modelo de `cases` (`Tick`, `Quote`,
> `AlertRule`, `MarketMessage`, `Subscribe`, `ApiError`, `tickFeed`). Prueba con `testApplication` (sin puertos), como
> `ServerTest`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Ktor frente a Spring Boot.** Una respuesta con pruebas.
- Firma: una prueba que arranca el módulo con `testApplication` y cuenta el tiempo, y un comentario con lo que Spring
  hace solo y Ktor pide escribir (escaneo, autoconfiguración, inyección)
- Casos: el tiempo medido. Responde en un comentario: Ktor es una librería de corrutinas donde todo es código
  (plugins y rutas explícitos); Spring es un *framework* que decide por el classpath y las anotaciones.

**02 🟢 Una ruta nueva.** El precio de referencia.
- Firma: `GET /reference/{ticker}` que devuelve el precio de referencia de `REFERENCE_PRICES`
- Casos: `ACME` → `"100.00"`; un ticker desconocido → 404 por `StatusPages`.

**03 🟢 Parámetros de consulta.** Varios tickers.
- Firma: `GET /quotes?tickers=ACME,NUBE` que filtra la lista
- Casos: dos cotizaciones; sin el parámetro, todas.

**04 🟢 `call.receive`.** Un cuerpo JSON.
- Firma: `POST /ticks` (protegido) que recibe un `Tick` y lo publica en el `PriceHub`
- Casos: después del POST, `GET /quotes/{ticker}` devuelve el precio nuevo.

**05 🟢 `call.receive` dos veces.** La trampa.
- Firma: una ruta de prueba que llama `call.receive<String>()` dos veces
- Casos: copia lo que pasa en la segunda (excepción o vacío: mídelo); explica por qué (el cuerpo es un *stream*).

**06 🟢 `StatusPages` con otro error.** Un `ApiError` nuevo.
- Firma: una excepción `MarketClosed` mapeada a 503 con su `ApiError`
- Casos: una ruta que la lanza responde 503 con el cuerpo.

**07 🟢 🎤 ¿Cómo funciona un plugin de Ktor?** Uno propio.
- Firma: `val RequestCounter = createApplicationPlugin("RequestCounter") { onCall { … } }` que cuenta peticiones
- Casos: tres peticiones → contador en 3. Responde en un comentario: un plugin se engancha a las fases del *pipeline*
  de una llamada (recibir, enrutar, responder).

**08 🟢 Sin `StatusPages`.** Medido.
- Firma: un módulo de prueba sin `StatusPages` con una ruta que lanza
- Casos: la respuesta es un 500 sin cuerpo útil (anótala); con `StatusPages`, el `ApiError`.

**09 🟢 JWT con otro rol.** `viewer`.
- Firma: una ruta `GET /admin/rules` protegida para `admin` y una `GET /rules` para cualquier token válido
- Casos: sin token 401; con `viewer`, solo la segunda.

**10 🟢 El `PriceHub` solo.** Sin servidor.
- Firma: pruebas de `PriceHub.publish` y `quote` sin Ktor
- Casos: el último precio por ticker; un ticker sin precios → `null`.

**11 🟢 Configuración en código.** El puerto.
- Firma: el `main` con el puerto tomado de una variable de entorno (`PORT`, por defecto 8081)
- Casos: una prueba de la función que lee el puerto con y sin la variable.

**12 🟢 Respuestas con estado.** `HttpStatusCode`.
- Firma: `DELETE /alerts` (protegido) que borra todas las reglas y responde 204
- Casos: 204 sin cuerpo; las reglas quedan vacías.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo manejas un cliente WebSocket lento?** Medido.
- Firma: un cliente WebSocket que tarda en leer y otro rápido, con el `PriceHub` publicando 200 ticks
- Casos: el rápido recibe todos; el lento pierde los viejos (`DROP_OLDEST`) y no frena al rápido. Responde en un
  comentario: un buffer por suscriptor con política de desborde (o `conflate` para el último valor).

**14 🟡 La sesión que no lee `incoming`.** La trampa medida.
- Firma: una ruta WebSocket ingenua (solo el `collect`, como estaba antes la de la lección) y la prueba de
  `subscribers` después de cerrar el cliente
- Casos: con la ingenua, el colector queda suscrito; con la de la lección, se va. Explica por qué.

**15 🟡 Resuscripción.** Cambiar de tickers.
- Firma: la ruta WebSocket acepta nuevos `Subscribe` en `incoming` y reemplaza la suscripción
- Casos: un cliente cambia de `ACME` a `NUBE` y deja de recibir `ACME`.

**16 🟡 Alertas por WebSocket.** De punta a punta.
- Firma: un cliente suscripto a `ACME`, una regla agregada por `POST /alerts` y precios que cruzan el umbral
- Casos: el cliente recibe la alerta una vez por cruce.

**17 🟡 Bloquear el hilo.** Medido.
- Firma: una ruta con `Thread.sleep(500)` y 10 peticiones concurrentes en un servidor real (puerto aleatorio), y la misma
  con `delay` o `withContext(Dispatchers.IO)`
- Casos: los tiempos totales; explica por qué un handler que bloquea frena a otros.

**18 🟡 `EngineMain` y `application.conf`.** Configuración en archivo.
- Firma: un `application.conf` (HOCON) con el puerto y el secreto JWT, y el módulo leyéndolos de
  `environment.config`
- Casos: una prueba con `testApplication { environment { config = MapApplicationConfig(…) } }`.

**19 🟡 Orden de los plugins.** Medido.
- Firma: un módulo que declara una ruta `authenticate` antes de instalar `Authentication`
- Casos: copia el error al arrancar; explica por qué el orden importa.

**20 🟡 🎤 Ktor y la inyección de dependencias.** Sin contenedor.
- Firma: el módulo recibiendo `PriceHub` y `JwtSettings` por parámetro (como la lección) y una variante con Koin o con
  el plugin de DI de Ktor (si lo agregas, anótalo en `docs/Versions.md`)
- Casos: las dos funcionan. Responde en un comentario por qué en Ktor la inyección "a mano" alcanza muchas veces.

**21 🟡 `CallLogging` y MDC.** Trazas.
- Firma: el plugin `CallLogging` con un `callIdMdc` y `CallId` que genera un id por petición
- Casos: la cabecera `X-Request-Id` vuelve en la respuesta; el log capturado lo trae.

**22 🟡 Validación de entrada.** `RequestValidation`.
- Firma: el plugin `RequestValidation` para `AlertRule` (ticker conocido, umbral positivo)
- Casos: inválido → 400 por `StatusPages` (mapea `RequestValidationException`).

**23 🟡 CORS.** Un cliente web.
- Firma: el plugin `CORS` con un origen permitido
- Casos: una petición con `Origin` permitido trae la cabecera; uno no permitido, no.

**24 🟡 Compresión.** Respuestas grandes.
- Firma: el plugin `Compression` y una ruta que devuelve 10 000 ticks
- Casos: con `Accept-Encoding: gzip`, la respuesta viene comprimida y es más chica.

**25 🟡 SSE en Ktor.** Otra forma de empujar.
- Firma: `sse("/prices/{ticker}")` (plugin SSE de Ktor) que manda los precios de un ticker
- Casos: un cliente SSE recibe 3 eventos. Compara con el SSE de `09 · webflux`.

**26 🟡 Limitar la tasa.** `RateLimit`.
- Firma: el plugin `RateLimit` en `GET /quotes` (5 por minuto por cliente)
- Casos: la sexta petición da 429.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Qué ganas y qué pierdes sin el *framework*?** Con un ejemplo.
- Firma: la misma API de cotizaciones en Ktor (esta) y en Spring WebFlux (`09 · webflux`), comparando líneas de código,
  tiempo de arranque y memoria
- Casos: una tabla medida. Responde en un comentario.

**28 🟠 Un plugin con configuración.** Precios en otra moneda.
- Firma: un plugin `CurrencyConverter` configurable (`install(CurrencyConverter) { rate = … }`) que convierte los precios
  de las respuestas a EUR cuando la petición lo pide
- Casos: con `?currency=EUR`, el precio convertido; sin él, USD.

**29 🟠 WebSocket con autenticación.** Token en la conexión.
- Firma: la ruta WebSocket dentro de `authenticate` con el token en la cabecera (o en el primer mensaje)
- Casos: sin token, la conexión se rechaza; con token, recibe precios.

**30 🟠 *Heartbeat* y tiempos.** Clientes muertos.
- Firma: `pingPeriod` y `timeout` en `WebSockets`, y un cliente que deja de responder
- Casos: el servidor cierra la sesión y el colector se va (`subscribers`).

**31 🟠 Velas por WebSocket.** Agregación en el servidor.
- Firma: un mensaje `Candle` (OHLC por ventana de N ticks) enviado además de los precios
- Casos: con un feed de semilla fija, las velas correctas.

**32 🟠 Persistencia de reglas.** Con Exposed o JDBC.
- Firma: las `AlertRule` guardadas en SQLite (JDBC de `04-data`, copiado: las secciones no dependen entre sí) en vez de en
  memoria
- Casos: al reiniciar el servidor (en la prueba), las reglas siguen.

**33 🟠 🎤 ¿Cómo escalarías el servidor de precios a varias instancias?** Diseño con prueba.
- Firma: dos instancias del módulo en la misma prueba compartiendo un `PriceHub` "remoto" (un canal de juguete que
  simula un broker)
- Casos: un cliente conectado a la instancia B recibe un precio publicado en A. Responde en un comentario (Redis/Valkey
  pub-sub, Kafka).

**34 🟠 Apagado ordenado.** Cerrar sesiones.
- Firma: un `ApplicationStopping` que avisa a las sesiones WebSocket antes de cerrar
- Casos: el cliente recibe un mensaje de cierre con razón.

**35 🟠 Métricas.** Micrometer.
- Firma: el plugin de métricas de Ktor con Micrometer y un registro simple
- Casos: después de tres peticiones, el contador de la ruta en 3.

**36 🟠 OpenAPI.** La documentación.
- Firma: la especificación OpenAPI de las rutas REST (con el plugin de Ktor o escrita a mano en YAML) servida en
  `/openapi`
- Casos: el documento lista `/quotes` y `/quotes/{ticker}`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 El servidor del Mercado completo.** Precios, velas, alertas y libro de órdenes.
- Firma: un libro de órdenes por ticker (`02-coroutines/channels`, como actor) detrás de `POST /orders` y sus ejecuciones
  publicadas por WebSocket
- Casos: dos órdenes que se cruzan producen una ejecución que llega a los suscriptores.

**38 🔴 Carga de WebSockets.** Miles de clientes.
- Firma: 2 000 clientes WebSocket contra un servidor real (puerto aleatorio) con el feed publicando
- Casos: todos reciben; anota memoria, hilos y latencia del último mensaje.

**39 🔴 Ktor nativo.** GraalVM o Kotlin/Native.
- Firma: el servidor compilado como imagen nativa (GraalVM) o el módulo en Kotlin/Native con el motor CIO (investiga qué
  soporta cada uno)
- Casos: arranca y responde; anota tiempo de arranque y memoria frente a la JVM.

**40 🔴 Un *gateway* de precios.** Varias fuentes.
- Firma: el servidor como cliente de tres fuentes de precios simuladas (con el cliente de `client`), que combina y
  reparte
- Casos: si una fuente cae, las otras siguen; el precio publicado es la mediana.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Precios y alertas por WebSocket.** Suscripción por ticker, difusión con `SharedFlow` y alertas de precio.
- Firma: `server/practice/Ex41PriceServer.kt` (el módulo extendido o uno propio) y `Ex41PriceServerTest.kt` con
  `testApplication`
- Reglas: cada cliente elige sus tickers y puede cambiarlos; las alertas se disparan una vez por cruce; un cliente lento
  recibe el último valor sin frenar a los demás.
- **Se verifica con:** pruebas con `testApplication` de que cada cliente recibe solo sus tickers, de que un cliente
  lento no frena a los demás (último valor) y de que al desconectarse no quedan corrutinas vivas (`subscribers` en 0).

[↑ Volver al índice](#índice)
