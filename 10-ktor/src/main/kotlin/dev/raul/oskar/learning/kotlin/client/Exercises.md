# Ejercicios: el cliente HTTP de Ktor

<!-- toc -->
## Índice

- [Ejercicios: el cliente HTTP de Ktor](#ejercicios-el-cliente-http-de-ktor)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `client` (sección `10-ktor`) · **Dónde se resuelven:** `client/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../client/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 10-ktor test --tests '*.client.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa el cliente de la lección
> (`marketClient`, `QuoteClient`, `TransferClient`, `TransferRequest`, `TransferReceipt`, `IDEMPOTENCY_HEADER`,
> `safeToRetry`) y prueba sin red con `MockEngine`, como `ClientTest`. Cuando haga falta un servidor, usa el de `server`
> en `testApplication` (con `client.engine`). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué se reutiliza el `HttpClient`?** Medido.
- Firma: 200 peticiones con un cliente por petición y con uno compartido, contra un servidor real (puerto aleatorio)
- Casos: el tiempo de cada estrategia y el número de conexiones (o hilos) abiertos. Responde en un comentario: el
  cliente tiene un pool de conexiones y sus corrutinas; se crea una vez y se cierra al final.

**02 🟢 Una petición nueva.** Todas las cotizaciones.
- Firma: `QuoteClient.quotesFor(tickers: Set<String>): List<Quote>` con un parámetro de consulta
- Casos: con `MockEngine`, comprueba la URL pedida (`request.url.parameters`).

**03 🟢 Cabeceras por defecto.** `defaultRequest`.
- Firma: un `User-Agent` y una cabecera `X-Client: bank-curso` en todas las peticiones
- Casos: `MockEngine` ve las dos cabeceras en cada petición.

**04 🟢 `body<T>()` con el modelo compartido.** Otro tipo.
- Firma: `suspend fun rules(): List<AlertRule>` contra `GET /rules` (respuesta armada en `MockEngine`)
- Casos: dos reglas deserializadas.

**05 🟢 `expectSuccess`.** Encendido y apagado.
- Firma: el mismo 500 con `expectSuccess = true` y `false`
- Casos: excepción en el primero; estado 500 en el segundo. Explica qué pasa si se deserializa un cuerpo de error.

**06 🟢 El motor.** CIO frente a Java.
- Firma: el mismo `marketClient` con `CIO.create()` y con el motor `Java` (agrega `ktor-client-java` si quieres;
  anótalo en `docs/Versions.md`)
- Casos: los dos responden contra un servidor real; comenta qué soporta cada uno.

**07 🟢 🎤 ¿Qué reintentarías y qué no?** Con pruebas.
- Firma: pruebas de `safeToRetry` y de `marketClient` con un GET, un POST sin clave y un POST con clave ante un 503
- Casos: se reintentan el GET y el POST con clave; el POST sin clave, no. Responde en un comentario: los métodos
  idempotentes y las peticiones con clave de idempotencia; nunca un 4xx.

**08 🟢 Contar intentos.** `MockEngine`.
- Firma: un `MockEngine` que falla N veces y luego responde, y el número de intentos para N = 0, 1, 2, 3
- Casos: 1, 2, 3, 4 intentos.

**09 🟢 `HttpTimeout`.** Por petición.
- Firma: un tiempo límite distinto para una petición puntual (`timeout { requestTimeoutMillis = … }`)
- Casos: la petición lenta falla con el tiempo corto y responde con el largo.

**10 🟢 Cerrar el cliente.** `use`.
- Firma: un cliente usado en `use { }` y una petición después de cerrarlo
- Casos: copia el error de usar un cliente cerrado.

**11 🟢 `bodyAsText`.** Cuando no hay modelo.
- Firma: leer un cuerpo de error como texto y parsearlo a `ApiError` a mano
- Casos: un 404 con su `ApiError`.

**12 🟢 Logging del cliente.** El plugin `Logging`.
- Firma: el plugin `Logging` (agrega `ktor-client-logging`) en nivel `HEADERS`
- Casos: la salida capturada tiene el método y la URL.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo elige Ktor el motor en multiplataforma?** Una respuesta con pruebas.
- Firma: una función `expect fun defaultEngine(): HttpClientEngine` simulada en la JVM (lección `11 · kmp` cuando exista)
  y un comentario con los motores por plataforma (CIO, OkHttp, Darwin, Js)
- Casos: en la JVM devuelve CIO. Responde en un comentario.

**14 🟡 Espera exponencial.** Medida.
- Firma: un `MockEngine` que falla tres veces y registra el instante de cada intento
- Casos: las esperas crecen (aproximadamente 1, 2, 4 × la base, con el tope); anota los valores medidos.

**15 🟡 Tiempo total con reintentos.** La trampa.
- Firma: tiempo límite de 1 s por intento y 3 reintentos contra un servidor que nunca responde
- Casos: el tiempo total medido (más de 4 s); explica por qué un tiempo límite alto con reintentos multiplica la espera.

**16 🟡 Un corte tras N fallas.** *Circuit breaker* a mano.
- Firma: `class CircuitBreaker(threshold, coolDown)` alrededor de `QuoteClient` que deja de llamar tras N fallas seguidas
- Casos: después de N fallas, falla rápido sin llamar (el `MockEngine` no recibe nada); después del enfriamiento, prueba
  de nuevo.

**17 🟡 Respuestas parciales.** Varias cotizaciones en paralelo.
- Firma: `suspend fun quotesConcurrently(tickers): Map<String, Quote?>` con `async` por ticker y un tiempo límite por
  cada uno
- Casos: con un ticker lento, el resultado tiene `null` para él y los demás llegan.

**18 🟡 La clave de idempotencia, de punta a punta.** Con un servidor.
- Firma: un servidor de prueba (en `testApplication`) que registra las claves recibidas y falla la primera vez
- Casos: el cliente reintenta y el servidor ve la misma clave dos veces (y no duplica el asiento si lo implementas).

**19 🟡 Autenticación en el cliente.** El plugin `Auth`.
- Firma: el plugin `Auth` con `bearer { loadTokens { … } }` contra `POST /alerts` del servidor (en `testApplication`)
- Casos: con el token de admin, 201; sin él, 401.

**20 🟡 🎤 ¿Qué pasa si tu POST se reintenta sin clave?** Medido.
- Firma: un servidor de prueba que cuenta asientos y falla después de guardar (simula la respuesta perdida), y un cliente
  que reintenta un POST sin clave
- Casos: dos asientos. Responde en un comentario.

**21 🟡 WebSocket desde el cliente.** Suscribirse.
- Firma: `fun prices(tickers: Set<String>): Flow<MarketMessage>` con `client.webSocket` que se suscribe y emite
- Casos: contra el servidor en `testApplication`, el `Flow` recibe precios; cancelar el colector cierra la sesión.

**22 🟡 Subidas y descargas.** *Streaming*.
- Firma: descargar los ticks como un archivo grande sin juntarlo en memoria (`bodyAsChannel`)
- Casos: el archivo descargado tiene el tamaño esperado.

**23 🟡 Cancelación.** Una petición en vuelo.
- Firma: una petición lenta lanzada en un `async` y cancelada
- Casos: la corrutina se cancela y el `MockEngine` registra la cancelación.

**24 🟡 Errores de red.** Sin servidor.
- Firma: el cliente contra un puerto cerrado con `CIO`
- Casos: la excepción de conexión; se reintenta (`retryOnExceptionIf`) y luego falla.

**25 🟡 Validación de la respuesta.** `HttpResponseValidator`.
- Firma: un validador que convierte un 422 con `ApiError` en una excepción de dominio propia
- Casos: el 422 llega como la excepción de dominio con el detalle.

**26 🟡 Caché HTTP.** El plugin `HttpCache`.
- Firma: el servidor de prueba responde con `Cache-Control: max-age=60` y el cliente con `HttpCache`
- Casos: la segunda petición no llega al servidor.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cómo pruebas un cliente HTTP?** Varias formas.
- Firma: el mismo cliente probado con `MockEngine`, contra el servidor en `testApplication` y contra un servidor real en
  un puerto
- Casos: qué detecta cada una (un error de serialización del servidor real que `MockEngine` no ve). Responde en un
  comentario.

**28 🟠 Un cliente generado.** Desde OpenAPI.
- Firma: un cliente escrito a partir de la especificación del 36 de `server` (a mano o con un generador: anótalo)
- Casos: las llamadas coinciden con las rutas del servidor.

**29 🟠 Reintentos con presupuesto.** No saturar un servidor caído.
- Firma: un presupuesto global de reintentos (por ejemplo, 10 % de las peticiones) compartido entre llamadas
- Casos: con el servidor caído, los reintentos no pasan del presupuesto.

**30 🟠 *Hedging*.** Pedir dos veces.
- Firma: una petición que, si no responde en 100 ms, lanza una segunda en paralelo y se queda con la primera respuesta
- Casos: con un servidor que a veces tarda, la latencia p99 baja (mídela); con un POST, no se hace (¿por qué?).

**31 🟠 HTTP/2.** Con OkHttp o Java.
- Firma: el cliente con un motor que soporte HTTP/2 contra un servidor Netty con HTTP/2 (si lo configuras)
- Casos: la versión del protocolo de la respuesta; anota qué motor lo soporta.

**32 🟠 Un SDK del Banco.** Cliente tipado.
- Firma: `class BankSdk(http)` con `accounts`, `transfer` (con clave de idempotencia) y errores tipados (`sealed`)
- Casos: contra `MockEngine`, cada error HTTP se convierte en su tipo.

**33 🟠 🎤 ¿Qué cambia en el cliente entre plataformas?** Investigación con prueba.
- Firma: una tabla de lo que soporta cada motor (WebSockets, HTTP/2, proxies, *timeouts*) con su fuente, y una prueba en la
  JVM con CIO para cada cosa que soporte
- Casos: responde en un comentario.

**34 🟠 Contrato del cliente con el servidor real.** Sin `MockEngine`.
- Firma: el `QuoteClient` probado contra `marketModule` en `testApplication` (como `ContractTest`)
- Casos: si el servidor cambia un campo, la prueba falla.

**35 🟠 Proxy y TLS.** Configuración del motor.
- Firma: el motor CIO con un proxy HTTP de prueba y un certificado propio (servidor Netty con TLS en la prueba)
- Casos: la petición pasa por el proxy; con un certificado no confiable, falla.

**36 🟠 Medir latencias.** Percentiles.
- Firma: 1 000 peticiones contra el servidor real y el cálculo de p50, p95 y p99
- Casos: la tabla; repite con un servidor con latencia variable.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un cliente de precios resiliente de punta a punta.** Con el servidor real.
- Firma: el cliente con reintentos, *circuit breaker*, *hedging* para GET y WebSocket con reconexión automática
- Casos: contra un servidor que se cae y vuelve (en la prueba), el `Flow` de precios sigue después de la reconexión.

**38 🔴 Cliente multiplataforma.** En `11-multiplatform`.
- Firma: el `QuoteClient` movido a un módulo común (cuando exista `11 · shared`) con un motor por plataforma
- Casos: las pruebas comunes corren en la JVM (y en la plataforma que tengas).

**39 🔴 Un balanceador en el cliente.** Varias instancias.
- Firma: un cliente que reparte las peticiones entre tres servidores (puertos) y saca de la lista al que falla
- Casos: con uno caído, todo sigue respondiendo.

**40 🔴 Reproducir tráfico.** Grabar y repetir.
- Firma: un plugin de cliente que graba peticiones y respuestas en un archivo y un `MockEngine` que las repite
- Casos: una sesión grabada contra el servidor real se repite igual sin red.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Cliente resistente de cotizaciones.** Reintentos con espera exponencial, tiempo límite y un corte tras N fallas
seguidas.
- Firma: `client/practice/Ex41ResilientClient.kt` y `Ex41ResilientClientTest.kt` con `MockEngine`
- Reglas: GET reintentado ante 5xx y fallas de red; POST solo con clave de idempotencia; tiempo límite por intento y
  total acotado; *circuit breaker* tras N fallas seguidas.
- **Se verifica con:** pruebas con `MockEngine` que cuentan los intentos, verifican que el tiempo límite salta y que un
  `POST` reintentado lleva siempre la misma clave de idempotencia.

[↑ Volver al índice](#índice)
