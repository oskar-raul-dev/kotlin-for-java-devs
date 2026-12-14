# Propuesta: secciones 14 a 19

<!-- toc -->
## Índice

- [Propuesta: secciones 14 a 19](#propuesta-secciones-14-a-19)
  - [Resumen](#resumen)
  - [Planificación](#planificación)
    - [Orden propuesto (fase E)](#orden-propuesto-fase-e)
    - [Infraestructura nueva](#infraestructura-nueva)
    - [Versiones a medir ⚠️](#versiones-a-medir-️)
  - [14 · `14-messaging` — Eventos y mensajería](#14--14-messaging--eventos-y-mensajería)
    - [`kafka` — Kafka con corrutinas y con Spring](#kafka--kafka-con-corrutinas-y-con-spring)
    - [`rabbitmq` — Colas AMQP con RabbitMQ](#rabbitmq--colas-amqp-con-rabbitmq)
    - [`jms` — JMS con ActiveMQ Artemis](#jms--jms-con-activemq-artemis)
    - [`cloudqueues` — SQS y Pub/Sub con emuladores](#cloudqueues--sqs-y-pubsub-con-emuladores)
    - [Candidatas extra para `14-messaging`](#candidatas-extra-para-14-messaging)
    - [`outbox` — Outbox transaccional y CDC](#outbox--outbox-transaccional-y-cdc)
    - [`inbox` — Inbox y consumidores idempotentes](#inbox--inbox-y-consumidores-idempotentes)
    - [`choreography` — Sagas por coreografía](#choreography--sagas-por-coreografía)
    - [`eventsourcing` — Event sourcing y CQRS sobre el ledger](#eventsourcing--event-sourcing-y-cqrs-sobre-el-ledger)
  - [15 · `15-distributed` — Servicios distribuidos](#15--15-distributed--servicios-distribuidos)
    - [`grpc` — gRPC con corrutinas](#grpc--grpc-con-corrutinas)
    - [`graphql` — Spring GraphQL](#graphql--spring-graphql)
    - [`observability` — Trazas, métricas y logs](#observability--trazas-métricas-y-logs)
    - [`saga` — Sagas y compensaciones](#saga--sagas-y-compensaciones)
    - [Candidatas para ampliar `15-distributed`](#candidatas-para-ampliar-15-distributed)
  - [16 · `16-performance` — Rendimiento en la JVM](#16--16-performance--rendimiento-en-la-jvm)
    - [`jmh` — Benchmarks con kotlinx-benchmark](#jmh--benchmarks-con-kotlinx-benchmark)
    - [`allocation` — Lo que cuesta cada construcción de Kotlin](#allocation--lo-que-cuesta-cada-construcción-de-kotlin)
    - [`profiling` — JFR, async-profiler y *flame graphs*](#profiling--jfr-async-profiler-y-flame-graphs)
    - [`nativeimage` — GraalVM Native Image](#nativeimage--graalvm-native-image)
  - [17 · `17-native` — Kotlin fuera de la JVM](#17--17-native--kotlin-fuera-de-la-jvm)
    - [`knative` — CLI en Kotlin/Native](#knative--cli-en-kotlinnative)
    - [`cinterop` — Llamar a C](#cinterop--llamar-a-c)
    - [`wasm` — Kotlin/Wasm](#wasm--kotlinwasm)
  - [18 · `18-ai` — Kotlin con IA](#18--18-ai--kotlin-con-ia)
    - [`llmclient` — Un cliente HTTP a mano](#llmclient--un-cliente-http-a-mano)
    - [`springai` — Spring AI](#springai--spring-ai)
    - [`rag` — Recuperación aumentada (RAG)](#rag--recuperación-aumentada-rag)
    - [`agents` — Agentes con Koog](#agents--agentes-con-koog)
    - [`mcp` — Un servidor MCP en Kotlin](#mcp--un-servidor-mcp-en-kotlin)
    - [`ml` — Aprendizaje automático clásico en la JVM](#ml--aprendizaje-automático-clásico-en-la-jvm)
    - [`deeplearning` — Redes neuronales con DJL y ONNX](#deeplearning--redes-neuronales-con-djl-y-onnx)
  - [19 · `19-concurrency-lab` — Laboratorio de concurrencia](#19--19-concurrency-lab--laboratorio-de-concurrencia)
    - [`jmm` — El modelo de memoria](#jmm--el-modelo-de-memoria)
    - [`lockfree` — Estructuras sin locks](#lockfree--estructuras-sin-locks)
    - [`lincheck` — Verificar linealizabilidad](#lincheck--verificar-linealizabilidad)
    - [`persistent` — Colecciones persistentes y CRDTs](#persistent--colecciones-persistentes-y-crdts)
  - [Proyectos 🐉 que cruzan secciones](#proyectos--que-cruzan-secciones)
    - [🐉 Mercado de punta a punta](#-mercado-de-punta-a-punta)
    - [🐉 Banco auditable](#-banco-auditable)
  - [Alternativas](#alternativas)
  - [Pendiente de decidir](#pendiente-de-decidir)
<!-- /toc -->

Propuesta de seis secciones nuevas para los números libres entre `13-spring-api` y los tracks legacy. Es un
**borrador para discutir**: nada de esto está en el temario, la checklist ni las rutas hasta que se apruebe. Cuando
se apruebe, cada lección pasa a [`Temario.md`](Temario.md) con el formato de siempre (mapeo Java → Kotlin, trampas,
40 ejercicios + ⚡) y este documento se archiva en `docs/archive/`.

Las versiones no están medidas: todo lo marcado ⚠️ se mide contra Maven Central al empezar la fase, como en B3 y B6,
y se confirma antes de fijarlo en [`Versions.md`](Versions.md).

[↑ Volver al índice](#índice)

## Resumen

| # | Sección | Lecciones | Build | Depende de | Docker |
|---|---|---|---|---|---|
| 14 | `14-messaging` · Eventos y mensajería | `kafka`, `rabbitmq`, `jms`, `cloudqueues`, `outbox`, `inbox`, `choreography`, `eventsourcing` | 3 | `02`, `04`, `09` | Kafka (KRaft), RabbitMQ, ActiveMQ Artemis, ElasticMQ (SQS), emulador de Pub/Sub, PostgreSQL |
| 15 | `15-distributed` · Servicios distribuidos | `grpc`, `graphql`, `observability`, `saga` | 3 | `09`, `10`, `14` | Grafana LGTM (o Jaeger), PostgreSQL, Kafka |
| 16 | `16-performance` · Rendimiento en la JVM | `jmh`, `allocation`, `profiling`, `nativeimage` | 2 | `01`, `02` (`nativeimage`: `09`, `10`) | — |
| 17 | `17-native` · Kotlin fuera de la JVM | `knative`, `cinterop`, `wasm` | 4 (fuera del composite) | `01` | — |
| 18 | `18-ai` · Kotlin con IA | `llmclient`, `springai`, `rag`, `agents`, `mcp`, `ml`, `deeplearning` | 3 | `02`, `04`, `09`, `10` | PostgreSQL con pgvector (modelo falso en pruebas) |
| 19 | `19-concurrency-lab` · Laboratorio de concurrencia | `jmm`, `lockfree`, `lincheck`, `persistent` | 2 | `01`, `02` | — |

Son 30 lecciones, unos 1 200 ejercicios, 30 ⚡ y 2 🐉. Las
[candidatas de `15-distributed`](#candidatas-para-ampliar-15-distributed) no entran en la cuenta hasta que se elijan.

[↑ Volver al índice](#índice)

## Planificación

### Orden propuesto (fase E)

La fase E (ver [`Plan-Cierre.md`](Plan-Cierre.md)) empezaría cuando se apruebe esta propuesta. Las secciones independientes van primero para que las que dependen de
Spring y Kafka encuentren todo listo:

| Tanda | Contenido | Por qué en ese orden |
|---|---|---|
| E.1 | `19-concurrency-lab` completa | Solo depende de `01` y `02`; refuerza lo que viene después |
| E.2 | `16-performance`: `jmh`, `allocation`, `profiling` | Independiente; las mediciones sirven de referencia a `nativeimage` |
| E.3 | `14-messaging`: `kafka`, `rabbitmq` | Primera sección con brokers en Docker: log y cola de trabajo, uno al lado del otro |
| E.4 | `14-messaging`: `jms`, `cloudqueues` | JMS y los emuladores; el mismo evento del Banco en cada broker para comparar garantías |
| E.5 | `14-messaging`: `outbox`, `inbox` | Usa el ledger de `13-spring-api` como modelo (copia mínima, decisión 22); el *relay* publica en Kafka y en RabbitMQ; primera vez con Debezium |
| E.6 | `14-messaging`: `choreography`, `eventsourcing` | La coreografía reusa el outbox y el inbox de la tanda anterior |
| E.7 | `15-distributed`: `grpc`, `graphql` | gRPC con `Flow` y GraphQL con `suspend` |
| E.8 | `15-distributed`: `observability`, `saga` (+ las candidatas que se aprueben) | Necesita Kafka (14) y dos servicios (`grpc`); `saga` se compara con `14 · choreography` |
| E.9 | `16-performance`: `nativeimage` + `17-native` | Los dos builds más pesados juntos (GraalVM y Kotlin/Native) |
| E.10 | `18-ai`: `ml`, `deeplearning` | Aprendizaje automático clásico y redes: envejece más despacio que la parte de LLMs |
| E.11 | `18-ai`: `llmclient`, `springai`, `rag`, `agents`, `mcp` | Al final: es lo que más rápido envejece; se miden las versiones el mismo día |
| E.12 | Los dos 🐉 y el cierre | Cruzan secciones; cierre con tag `phase-e` |

Cada tanda termina con commit + tag (`b11-batchN`) y pruebas con todas las bases y contenedores arriba, sin SKIPPED.

[↑ Volver al índice](#índice)

### Infraestructura nueva

- `docker/kafka/compose.yaml`: Kafka en modo KRaft (sin ZooKeeper), puerto **29092** (sigue la convención de
  puertos 2xxxx de la decisión 19). En las pruebas, Testcontainers (`testcontainers-kafka` ⚠️).
- `docker/rabbitmq/compose.yaml`: RabbitMQ con el plugin de administración; AMQP 5672 → **25672** y la consola
  15672 → **25673** ⚠️ (no cabe en la convención de anteponer un 2). Pruebas con `testcontainers-rabbitmq` ⚠️.
- `docker/artemis/compose.yaml`: ActiveMQ Artemis; 61616 → **26161** y consola 8161 → **28161** ⚠️ (tampoco cabe).
  Pruebas con el `ArtemisContainer` de `testcontainers-activemq` ⚠️.
- `docker/cloud/compose.yaml`: emuladores de colas en la nube sin cuenta: ElasticMQ (compatible con SQS, Apache 2)
  9324 → **29324** y el emulador de Pub/Sub (imagen `google-cloud-cli:emulators` ⚠️) 8085 → **28085**. LocalStack
  como alternativa para SQS + SNS ⚠️ (comprobar la licencia y si la edición comunitaria sigue sin pedir cuenta).
  Pruebas con `testcontainers-localstack`/`testcontainers-gcloud` ⚠️ o el contenedor genérico.
- Debezium para `14 · outbox`: el motor embebido (`debezium-embedded` + conector de PostgreSQL ⚠️) corre dentro del
  proceso, sin Kafka Connect. El PostgreSQL de esas pruebas arranca con `wal_level=logical` desde Testcontainers;
  `docker/postgres` no cambia.
- `docker/pgvector/compose.yaml`: PostgreSQL con la extensión pgvector (imagen `pgvector/pgvector` ⚠️, la misma
  versión mayor que `postgres:17.2`) en **25433**, solo para `18-ai/rag`.
- Modelos de `18-ai`: el modelo ONNX de *embeddings* (pequeño, ⚠️ cuál y su licencia) y los motores nativos de DJL se
  bajan con una tarea de Gradle a `build/` con *checksum*; nada de modelos en el repo.
- `docker/observability/compose.yaml`: Grafana LGTM en una imagen (OTLP en **24317/24318**, Grafana en **23000**)
  para ver trazas, métricas y logs a mano. Las pruebas no lo necesitan: usan un exportador en memoria.
- GraalVM: un JDK aparte en `.sdkmanrc` solo para `16-performance/nativeimage` (⚠️ versión de GraalVM CE para 21).
- Kotlin/Native y Wasm: los baja el plugin de Gradle; `17-native` va fuera del composite, como `12-android`.

[↑ Volver al índice](#índice)

### Versiones a medir ⚠️

| Pieza | Para |
|---|---|
| kafka-clients, Spring for Apache Kafka (del BOM de Boot 4.2), `testcontainers-kafka` | 14 |
| amqp-client de RabbitMQ, Spring AMQP (BOM), imagen de RabbitMQ, `testcontainers-rabbitmq` | 14 |
| Jakarta JMS 3.1 y cliente de Artemis (BOM), imagen de Artemis, `testcontainers-activemq` | 14 |
| AWS SDK for Kotlin (`sqs`, `sns`), `google-cloud-pubsub` (`libraries-bom`), ElasticMQ, LocalStack, emulador de Pub/Sub | 14 |
| Debezium (motor embebido y conector de PostgreSQL) | 14 |
| grpc-kotlin, grpc-java, protobuf-kotlin, plugin `com.google.protobuf` | 15 |
| Spring GraphQL (BOM), OpenTelemetry (BOM + agente), Micrometer Tracing (BOM) | 15 |
| kotlinx-benchmark, JMH, async-profiler, GraalVM CE, plugin `org.graalvm.buildtools.native` | 16 |
| Kotlin/Native y Kotlin/Wasm (mismo 2.4.21 de la base), kotlinx-io | 17 |
| Spring AI, Koog, MCP Kotlin SDK, Ktor client (3.6.2, ya fijado) | 18 |
| Imagen de pgvector, modelo ONNX de *embeddings*, ONNX Runtime para Java | 18 |
| Kotlin DataFrame, Kandy, Multik, Tribuo o Smile (licencia), DJL (y su motor PyTorch para arm64) | 18 |
| Lo que se apruebe de las [candidatas de 15](#candidatas-para-ampliar-15-distributed) (Temporal, jetcd, Pact JVM…) | 15 |
| Lincheck, atomicfu (0.33.0, ya fijado), kotlinx-collections-immutable | 19 |

[↑ Volver al índice](#índice)

## 14 · `14-messaging` — Eventos y mensajería

**Objetivo:** producir y consumir eventos desde Kotlin sin perder ni duplicar nada, con los cuatro modelos de
mensajería que se encuentran en la práctica (log con Kafka, colas AMQP con RabbitMQ, JMS con ActiveMQ Artemis y colas
gestionadas en la nube con SQS y Pub/Sub, estas sobre emuladores). Después, los patrones que hacen fiable un sistema
de eventos (outbox con CDC, inbox, saga por coreografía) y el ledger como un log de eventos. Los patrones de
integración clásicos (*router*, *splitter*, *aggregator*, *claim check*…) van como ejercicios marcados (EIP) en la
lección del broker donde mejor encajan. Para quien viene de Java: las mismas APIs, pero con corrutinas en lugar de
*polling* manual con hilos y de *callbacks*, y `sealed interface` para los eventos en lugar de jerarquías con
`instanceof`.

**Build:** un subproyecto por lección (como `09-spring`), porque `kafka`, `rabbitmq`, `jms` y `cloudqueues` tienen
una parte sin Spring y otra con Spring Boot. Paquete `cases` con una copia mínima del ledger y de los ticks, y una
interfaz común `EventPublisher` que implementan los brokers (la usan `outbox` y `choreography`).

[↑ Volver al índice](#índice)

### `kafka` — Kafka con corrutinas y con Spring

**Temas:** el cliente puro: `KafkaProducer`/`KafkaConsumer` desde Kotlin; serializar eventos con
kotlinx-serialization; *poll loop* dentro de una corrutina (`Dispatchers.IO`, cancelación cooperativa con
`wakeup()`); `Flow` de registros; particiones y orden por clave; *commit* manual de *offsets*; *rebalance* y
`ConsumerRebalanceListener`. Con Spring for Apache Kafka: `@KafkaListener` con funciones `suspend`; `KafkaTemplate` y
su `CompletableFuture` con `await()`; configuración con `@ConfigurationProperties`; manejo de errores
(`DefaultErrorHandler`, reintentos con *backoff*, DLT); pruebas con `@EmbeddedKafka` frente a Testcontainers.
Patrones de integración que se practican aquí: *aggregator* y *resequencer*.

**Código:**

- `TickEvent.kt`: `@Serializable sealed interface MarketEvent` con `TickReceived`, `TradeExecuted`.
- `EventSerde.kt`: `Serializer`/`Deserializer` genéricos sobre `KSerializer<T>`.
- `Producers.kt`: `suspend fun KafkaProducer<K, V>.sendAwait(record): RecordMetadata` (puente del `Callback` con
  `suspendCancellableCoroutine`).
- `Consumers.kt`: `fun <K, V> KafkaConsumer<K, V>.records(topics): Flow<ConsumerRecord<K, V>>` con `wakeup()` al
  cancelar y *commit* después de procesar.
- `Main.kt`: publica 10 000 ticks y los consume agrupados por ticker.
- Subproyecto Spring: `SpringKafkaApp.kt`, `TransferEvents.kt` (eventos del Banco), `TransferListener.kt`
  (`suspend` + idempotencia por `eventId`), `KafkaConfig.kt` (error handler con DLT).
- Pruebas: `KafkaTest` (Testcontainers): orden por clave, *commit* tras procesar, cancelación limpia del `Flow`;
  `SpringKafkaTest` (Testcontainers + `@ServiceConnection`), `ErrorHandlingTest`.

**Ideas de ejercicios:**

- 🟢 Publicar un `TickReceived` y leerlo de vuelta con su clave.
- 🟢 Elegir la clave de partición para que los ticks de un mismo ticker conserven el orden.
- 🟢 Un `@KafkaListener` que registra cada `TransferRequested`.
- 🟡 `sendAwait` con *timeout* y cancelación: ¿qué pasa con el registro si se cancela la corrutina?
- 🟡 Consumidor que hace *commit* cada N registros o cada T segundos, lo que llegue primero.
- 🟡 Reintentos con *backoff* exponencial en Spring y un `DeserializationException` que no se reintenta.
- 🟡 Cabeceras: propagar el `correlationId` desde el productor hasta el log del consumidor.
- 🟠 Detectar un *rebalance* a mitad de lote y no procesar dos veces lo que ya se procesó.
- 🟠 *Dead letter topic*: los eventos que no se pueden deserializar van a otro *topic* con el error en una cabecera.
- 🟠 Comparar `@EmbeddedKafka` con Testcontainers: qué prueba cada uno y qué no.
- 🟠 *Resequencer* (EIP): reordenar por número de secuencia los ticks que llegan desordenados, con una espera máxima.
- 🔴 Consumidor con paralelismo por partición (una corrutina por partición asignada) sin romper el orden.
- 🔴 *Aggregator* (EIP): resumen por cuenta de los `TransferCompleted` cada 5 minutos, con un mismo evento entregado
  dos veces contado una sola vez.
- 🎤 ¿Por qué `poll` no es *thread-safe* y cómo lo resuelve tu `Flow`?
- 🎤 ¿Qué garantiza `acks=all` + `enable.idempotence=true` y qué no?

**⚡ Velas en vivo:** un consumidor de ticks que arma velas de 1 minuto por ticker y las publica en otro *topic*,
tolerando ticks tardíos y duplicados (`withFlaws` de `cases`), con pruebas que reinician el consumidor a mitad del
flujo y comprueban que no faltan ni sobran velas.

[↑ Volver al índice](#índice)

### `rabbitmq` — Colas AMQP con RabbitMQ

**Temas:** AMQP 0-9-1: *exchanges* (`direct`, `topic`, `fanout`, `headers`), colas y *bindings*; `ack`/`nack`/`reject`
y `prefetch` (QoS); *publisher confirms* como función `suspend`; colas *quorum* frente a clásicas; DLX y TTL para
reintentos diferidos; RabbitMQ Streams frente a Kafka; Spring AMQP (`@RabbitListener` con `suspend`,
`RabbitTemplate`). La diferencia de fondo con Kafka: una cola de trabajo que se vacía frente a un log que se relee.
Patrones de integración que se practican aquí: *competing consumers*, *content-based router* y *wire tap*.

**Código:**

- `Topology.kt` (exchange `topic` `bank.events`, *routing keys* `transfer.requested.<moneda>`),
  `ConfirmingPublisher.kt` (`suspend fun publish` sobre los *confirms* con `suspendCancellableCoroutine`),
  `Deliveries.kt` (`Flow` de entregas con `ack` manual tras procesar), `RetryTopology.kt` (DLX + TTL por nivel).
- Subproyecto Spring: `TransferRabbitListener.kt`, `RabbitConfig.kt`.
- Pruebas: `RabbitTest` (Testcontainers): *routing* por clave, un mensaje sin `ack` se reentrega al cerrar el
  canal, `prefetch` limita los mensajes en vuelo.

**Ideas de ejercicios:**

- 🟢 Publicar en un exchange `direct` y consumir desde la cola enlazada.
- 🟢 *Routing keys* `topic` con `*` y `#`: qué cola recibe cada transferencia.
- 🟡 `prefetch` 1 frente a 100 con un consumidor lento: medir el reparto entre dos consumidores.
- 🟡 *Publisher confirms*: `publish` que suspende hasta el `ack` del broker y falla con `nack`.
- 🟡 *Wire tap* (EIP): copiar todas las transferencias a una cola de auditoría con un exchange `fanout`, sin tocar al
  productor.
- 🟠 *Content-based router* (EIP): enrutar por moneda e importe con un exchange `headers` frente a hacerlo en el
  consumidor; qué se pierde en cada caso.
- 🟠 Reintentos diferidos con DLX + TTL (1 s, 10 s, 60 s) sin bloquear la cola principal.
- 🟠 Cola *quorum* frente a clásica no durable: reiniciar el contenedor a mitad y comprobar qué sobrevive.
- 🔴 Orden por cuenta con el *consistent hash exchange* y un consumidor por partición.
- 🎤 ¿RabbitMQ o Kafka? Cola de trabajo frente a log, con un caso para cada uno.

**⚡ Cola de transferencias:** *work queue* de `TransferRequested` con tres *workers*, `ack` solo después de
persistir, reintentos con *backoff* por DLX, cuarentena tras N fallos y una prueba que mata un *worker* a mitad sin
perder ni duplicar transferencias.

[↑ Volver al índice](#índice)

### `jms` — JMS con ActiveMQ Artemis

**Temas:** Jakarta JMS 3.1 (`jakarta.jms`, `JMSContext`); colas frente a tópicos, suscripciones durables y
compartidas; modos de acuse (`AUTO`, `CLIENT`, `DUPS_OK`, sesión transaccionada); selectores de mensajes; el modelo
de Artemis (direcciones, *anycast*/*multicast*); *request/reply* con `JMSReplyTo` y `JMSCorrelationID`; Spring JMS
(`@JmsListener`, `JmsTemplate` y `JmsClient` ⚠️); por qué JMS sigue tan presente en banca y sistemas heredados.
Patrones de integración que se practican aquí: *request-reply*, *message filter* (selectores) y *scatter-gather*.

**Código:**

- `JmsSuspend.kt` (extensiones `suspend` sobre `JMSContext`, `receive` en `Dispatchers.IO` con cancelación),
  `Selectors.kt`, `RequestReply.kt` (`suspend fun request(...): Reply` con *timeout* y correlación).
- Subproyecto Spring: `StatementListener.kt` (extractos en formato de ancho fijo, como los de un *core* bancario).
- Pruebas: `JmsTest` (Testcontainers): *rollback* de la sesión reentrega, el selector filtra por moneda, una
  suscripción durable recibe lo publicado mientras estaba desconectada.

**Ideas de ejercicios:**

- 🟢 Enviar y recibir un `TextMessage` con `JMSContext`.
- 🟡 Selector `currency = 'EUR' AND amount > 1000` y qué pasa con los mensajes que no casan.
- 🟡 Consumir y escribir en PostgreSQL sin XA: qué pasa si falla entre los dos *commits* (y cómo lo arregla un inbox).
- 🟠 *Request/reply* como `suspend fun` con *timeout*, correlación y cola de respuestas temporal.
- 🟠 Suscripción compartida y durable en Artemis frente a un grupo de consumidores de Kafka.
- 🟠 *Scatter-gather* (EIP): pedir el tipo de cambio a tres proveedores simulados por *request/reply* y quedarse con
  el mejor que llegue dentro del plazo (`select` sobre las respuestas).
- 🔴 *Message groups* (`JMSXGroupID`) para conservar el orden por cuenta con varios consumidores.
- 🎤 ¿Qué aporta JMS como estándar y qué pierdes frente a la API nativa del broker?

**⚡ Pasarela al core:** un *core* bancario simulado que solo habla JMS *request/reply* con mensajes de ancho fijo,
envuelto en una API `suspend` tipada con *timeouts*, correlación, DLQ y reintentos, con pruebas contra Artemis en
Testcontainers.

[↑ Volver al índice](#índice)

### `cloudqueues` — SQS y Pub/Sub con emuladores

**Temas:** colas gestionadas sin cuenta en la nube: SQS sobre ElasticMQ (o LocalStack ⚠️) con el AWS SDK for Kotlin,
que ya es `suspend` de serie; *visibility timeout*, *long polling*, colas FIFO (`MessageGroupId`, deduplicación),
DLQ con `maxReceiveCount`; SNS → SQS en abanico (solo LocalStack ⚠️); Google Cloud Pub/Sub con su emulador
(*ordering keys*, *ack deadline*, `ApiFuture` → `await`; ⚠️ qué no soporta el emulador); un puerto común para
cambiar de proveedor y lo que un emulador **no** prueba (IAM, cuotas, latencias reales). Patrones de integración que
se practican aquí: *claim check* y *splitter*.

**Código:**

- `QueuePort.kt` (`send`, `receive(): Flow<Message>`, `ack`), `SqsQueue.kt`, `PubSubQueue.kt`,
  `VisibilityExtender.kt` (corrutina hermana que extiende el *timeout* mientras se procesa).
- Pruebas: `QueuePortContract` abstracto con subclases SQS y Pub/Sub (el patrón de `LedgerRepositoryContract`),
  SKIPPED si el emulador no está.

**Ideas de ejercicios:**

- 🟢 Enviar y recibir de SQS con el SDK de Kotlin contra ElasticMQ.
- 🟢 Publicar y suscribirse en el emulador de Pub/Sub.
- 🟡 *Long polling* frente a *short polling*: llamadas y latencia medidas.
- 🟡 *Visibility timeout* vencido: el mensaje reaparece; extenderlo desde una corrutina hermana.
- 🟡 *Claim check* (EIP): un extracto que pasa del tamaño máximo de mensaje de SQS se guarda aparte y el mensaje solo
  lleva la referencia.
- 🟠 *Splitter* (EIP): partir un extracto en un mensaje por movimiento, con el número de piezas para poder rearmarlo.
- 🟠 Cola FIFO con `MessageGroupId` por cuenta y deduplicación por `eventId`.
- 🟠 *Ordering keys* en Pub/Sub: qué pasa con el orden después de un `nack`.
- 🔴 El mismo `QueuePortContract` sobre SQS, Pub/Sub, RabbitMQ y Kafka, documentando qué garantía no se puede igualar.
- 🎤 ¿Qué pruebas no puedes hacer contra un emulador y exigen la nube real?

**⚡ Ingesta de extractos:** los extractos llegan a una cola FIFO de SQS, un *worker* los concilia contra el ledger y
publica el resultado en Pub/Sub; los mensajes envenenados van a la DLQ, y una prueba fuerza reentregas y comprueba
que nada se concilia dos veces.

[↑ Volver al índice](#índice)

### Candidatas extra para `14-messaging`

Por si se quiere otra tecnología (como lección o como ejercicio 🔴 dentro de una existente):

| Tecnología | Qué enseña | Local |
|---|---|---|
| NATS + JetStream | Mensajería ligera, *subjects*, *request/reply* nativo, *streams* persistentes; cliente `jnats` | Un binario o imagen oficial, arranca en milisegundos |
| MQTT (Eclipse Mosquitto) | El protocolo de IoT y móvil: QoS 0/1/2, *retained*, *last will*; cliente HiveMQ o Paho | Imagen `eclipse-mosquitto`; enlaza con `12-android` |
| Valkey Streams | *Consumer groups*, `XACK`, `XPENDING`/`XCLAIM`: una cola sin broker nuevo | Valkey ya está en el repo (`docker/valkey`) |
| Apache Pulsar | Log + colas en uno, *tiered storage*, suscripciones `shared`/`key_shared` | Imagen `standalone`, pesada |
| Azure Service Bus | Sesiones, *dead-lettering*, transacciones | Emulador oficial en Docker ⚠️ (requisitos y licencia) |

[↑ Volver al índice](#índice)

### `outbox` — Outbox transaccional y CDC

**Temas:** el problema del *dual write* (base + broker); tabla `outbox` en la misma transacción; *relay* que publica
y marca (*polling* con `SELECT … FOR UPDATE SKIP LOCKED`); *change data capture* con Debezium: leer la tabla
`outbox` del log de PostgreSQL (replicación lógica, `wal_level=logical`) con su *outbox event router*, con el motor
embebido en el proceso o con Kafka Connect ⚠️; *polling* frente a CDC (retraso, carga en la base, operación, el
*slot* de replicación); *at-least-once* y por qué el consumidor tiene que ser idempotente (lección siguiente).

**Código:**

- `OutboxRepository.kt` (JDBC sobre PostgreSQL), `OutboxRelay.kt` (corrutina con intervalo y lotes, que publica a
  través del `EventPublisher` de `cases`: la misma prueba pasa con Kafka y con RabbitMQ), `DebeziumRelay.kt` (motor
  embebido que publica lo que lee del log), `TransferService.kt` (transferencia + evento en una transacción).
- Pruebas: `OutboxTest`: matar el *relay* a mitad de lote y comprobar que no se pierde nada; dos *relays* en
  paralelo sin duplicar gracias a `SKIP LOCKED`; `RelayContract` abstracto con las dos implementaciones (*polling* y
  Debezium) pasando las mismas pruebas.

**Ideas de ejercicios:**

- 🟢 Escribir transferencia y evento en la misma transacción; un *rollback* no deja evento.
- 🟡 *Relay* que publica en orden de inserción por agregado.
- 🟡 Limpieza de la tabla `outbox` sin bloquear al *relay*.
- 🟠 Dos instancias del *relay* con `FOR UPDATE SKIP LOCKED`: demostrar con una prueba que no duplican.
- 🟠 Debezium con el *outbox event router*: el *topic* sale del tipo de agregado y la clave, de su id.
- 🟠 Debezium parado una hora: qué pasa con el *slot* de replicación y el disco, y desde dónde retoma.
- 🔴 Medir el retraso extremo a extremo (transacción → consumo) con *polling*, `LISTEN/NOTIFY` y CDC.
- 🎤 ¿Por qué no basta con publicar en Kafka después del `commit`?
- 🎤 ¿*Polling* o CDC? Argumentos con las mediciones.

**⚡ Transferencias a prueba de caídas:** inyectar fallos (excepción antes y después del `send`, reinicio del
*relay*, mensaje duplicado) y demostrar con pruebas, con los dos *relays*, que cada transferencia produce exactamente
un movimiento en el consumidor.

[↑ Volver al índice](#índice)

### `inbox` — Inbox y consumidores idempotentes

**Temas:** por qué *at-least-once* obliga a la idempotencia; idempotencia natural (*upsert*, asignar en lugar de
sumar) frente a la registrada; tabla inbox con clave `(consumer, eventId)` en la misma transacción que el efecto
(`INSERT … ON CONFLICT DO NOTHING`); el inbox como cola: guardar al recibir y procesar después, en orden por agregado;
ventana de deduplicación y limpieza; mensajes envenenados y *parking lot*; reintentos sin perder el orden por cuenta;
transacciones de Kafka (*read-process-write*, `isolation.level=read_committed`) frente al inbox: qué cubre cada uno
y por qué las de Kafka no cubren la escritura en PostgreSQL.

**Código:**

- `Inbox.kt` (JDBC sobre PostgreSQL), `IdempotentHandler.kt` (`suspend fun handleOnce(event, block)`: efecto y
  registro en una transacción), `OrderedInboxProcessor.kt` (una corrutina por agregado), `ParkingLot.kt`,
  `KafkaTransactions.kt`.
- Pruebas: `InboxTest`: el mismo evento entregado tres veces aplica un solo movimiento; un mensaje envenenado detiene
  su cuenta pero no las demás; `ExactlyOnceKafkaTest`: qué duplicado evita una transacción de Kafka y cuál no.

**Ideas de ejercicios:**

- 🟢 `handleOnce` con `INSERT … ON CONFLICT DO NOTHING`.
- 🟢 Clasificar los *handlers* del Banco en naturalmente idempotentes y no idempotentes, con una prueba de cada uno.
- 🟡 Dos consumidores distintos del mismo evento: cada uno lo procesa una vez gracias a la clave `(consumer, eventId)`.
- 🟡 Limpieza con ventana de 7 días: qué pasa si llega un duplicado de hace 8.
- 🟠 Inbox como cola ordenada por cuenta: guardar al recibir y procesar en orden de secuencia, con huecos que esperan.
- 🟠 *Parking lot*: un mensaje envenenado aparta su cuenta sin bloquear el resto, y se reprocesa a mano.
- 🔴 Transacciones de Kafka *read-process-write* frente a inbox: demostrar con pruebas qué duplicado evita cada uno.
- 🎤 ¿Por qué el *exactly once* de Kafka no te salva si el efecto es escribir en PostgreSQL?

**⚡ Ledger idempotente:** un consumidor de movimientos que recibe duplicados, desorden y un mensaje envenenado, y deja
el ledger cuadrado, con una prueba que reinicia el consumidor en puntos aleatorios.

[↑ Volver al índice](#índice)

### `choreography` — Sagas por coreografía

**Temas:** la saga sin director: cada servicio reacciona a eventos y emite los suyos; el flujo `TransferRequested →
FundsDebited → FundsCredited → TransferCompleted` y el camino de error `CreditRejected → DebitCompensated →
TransferFailed`; correlación (`transferId`, `causationId`); un *process manager* que solo observa y deriva el estado;
*timeouts* con mensajes programados (DLX + TTL en RabbitMQ o una tabla de *timers*); ciclos de eventos y cómo
evitarlos; depurar un flujo que no tiene dueño; cuándo pasar a orquestación (`15 · saga`).

**Código:**

- `TransferEvents.kt` (`sealed interface`), `DebitService.kt` y `CreditService.kt` (dos servicios en el mismo proceso
  sobre Kafka, cada uno con el outbox y el inbox de las lecciones anteriores), `TransferTracker.kt` (*process
  manager*), `Timeouts.kt`.
- Pruebas: `ChoreographyTest`: camino feliz; un crédito rechazado compensa el débito; un evento perdido acaba en
  *timeout* y compensación; duplicados en cada paso.

**Ideas de ejercicios:**

- 🟢 Los eventos como `sealed interface` y un `when` exhaustivo por servicio.
- 🟡 `correlationId` y `causationId`: reconstruir la historia de una transferencia leyendo el log.
- 🟡 Compensación idempotente: un `DebitCompensated` entregado dos veces devuelve el dinero una vez.
- 🟠 *Timeout* con mensaje programado: el crédito no responde en 30 s y se compensa.
- 🟠 *Process manager* que deriva el estado de cada transferencia solo con eventos y responde «transferencias
  atascadas».
- 🔴 Añadir un paso de control de riesgo sin tocar los servicios existentes, y anotar lo que costó para compararlo con
  `15 · saga`.
- 🎤 ¿Coreografía u orquestación? ¿Cuándo se vuelve inmanejable la coreografía?

**⚡ Transferencia coreografiada:** dos servicios con outbox e inbox, compensación, *timeout* de un evento perdido y
una prueba que mata cada servicio en cada paso y comprueba que los saldos cuadran al final.

[↑ Volver al índice](#índice)

### `eventsourcing` — Event sourcing y CQRS sobre el ledger

**Temas:** el estado como *fold* de eventos (`events.fold(Account.empty, Account::apply)`); `sealed interface`
para eventos y comandos; *aggregate* que decide y emite; concurrencia optimista por versión del *stream*;
proyecciones (lado de lectura) y *replay*; *snapshots*; versionado de eventos (*upcasting*).

**Código:**

- `Events.kt` (`AccountOpened`, `Deposited`, `Withdrawn`, `TransferDebited`, `TransferCredited`),
  `Commands.kt`, `Account.kt` (`decide(command): List<Event>`, `apply(event): Account`),
  `EventStore.kt` (interfaz + `InMemoryEventStore` + `PostgresEventStore` con `expectedVersion`),
  `Projections.kt` (saldos y movimientos por cuenta), `Upcasters.kt`.
- Pruebas: `AccountTest` en estilo *given events / when command / then events*, `EventStoreContract` (memoria y
  PostgreSQL), `ProjectionTest` (*replay* desde cero = mismo resultado).

**Ideas de ejercicios:**

- 🟢 `apply` para cada evento con un `when` exhaustivo sobre la `sealed interface`.
- 🟢 DSL de prueba `given(...) whenever(...) then(...)`.
- 🟡 Rechazar un retiro sin fondos devolviendo un error de dominio, no una excepción.
- 🟡 Proyección «saldo por día» reconstruida con *replay*.
- 🟠 Conflicto de versión: dos comandos concurrentes sobre la misma cuenta; uno reintenta.
- 🟠 *Snapshot* cada 100 eventos y prueba de que el estado es el mismo con y sin él.
- 🔴 *Upcasting*: un evento v1 sin moneda se lee como v2 con `USD` por defecto, sin migrar la tabla.
- 🎤 ¿Cuándo **no** usarías event sourcing?

**⚡ Ledger auditable:** el ledger de doble partida como event store: transferencias entre cuentas (dos *streams*),
proyección de saldos, consulta «saldo al 31 de marzo» por *replay* hasta una fecha, y una conciliación que compara
la proyección con el *fold* directo.

[↑ Volver al índice](#índice)

## 15 · `15-distributed` — Servicios distribuidos

**Objetivo:** que varios servicios en Kotlin hablen entre sí con contratos fuertes, y poder seguir una petición de
punta a punta. **Build:** un subproyecto por lección; `grpc` tiene `proto` (los `.proto` y el código generado),
`server` y `client`.

[↑ Volver al índice](#índice)

### `grpc` — gRPC con corrutinas

**Temas:** `.proto` y el plugin de Gradle; stubs `suspend` de grpc-kotlin; los cuatro tipos de llamada (unaria,
*server streaming* como `Flow`, *client streaming*, bidireccional); *deadlines* y cancelación que se propaga;
`Status` y errores; interceptores; protobuf frente a JSON (tamaño y velocidad, medidos).

**Código:**

- `proto/market.proto` (`QuoteService`: `GetQuote`, `StreamTicks`, `PlaceOrders`, `Trade`).
- `QuoteServiceImpl.kt` (`override suspend fun getQuote`, `override fun streamTicks(): Flow<Tick>`),
  `GrpcServer.kt`, `QuoteClient.kt`, `LoggingInterceptor.kt`.
- Pruebas: `GrpcTest` con servidor *in-process*: cancelar el `Flow` en el cliente cancela el servidor; *deadline*
  vencido da `DEADLINE_EXCEEDED`.

**Ideas de ejercicios:**

- 🟢 Llamada unaria `GetQuote` y su mapeo a un `data class` de dominio.
- 🟡 *Server streaming* de ticks como `Flow` con `take(10)` en el cliente: ¿se entera el servidor?
- 🟡 Mapear excepciones de dominio a `Status` en un interceptor.
- 🟠 Bidireccional: órdenes que entran, ejecuciones que salen, con *backpressure*.
- 🟠 Comparar tamaño y tiempo de serializar 100 000 ticks en protobuf y en JSON.
- 🔴 Reintentos con política de servicio (`retryPolicy`) y prueba de que no reintenta lo no idempotente.
- 🎤 ¿Qué ventaja da un `Flow` frente al `StreamObserver` de grpc-java?

**⚡ Bolsa por gRPC:** servicio de órdenes con libro de órdenes en memoria, *streaming* bidireccional de órdenes y
ejecuciones, y un cliente de carga que lanza 10 000 órdenes desde 100 corrutinas con *deadline*.

[↑ Volver al índice](#índice)

### `graphql` — Spring GraphQL

**Temas:** esquema primero (`schema.graphqls`); `@QueryMapping`, `@SchemaMapping` con funciones `suspend`;
el problema N+1 y `@BatchMapping`; nulabilidad de GraphQL frente a la de Kotlin; suscripciones con `Flow`;
pruebas con `GraphQlTester`.

**Código:**

- `schema.graphqls` (cuentas, movimientos, transferencias), `AccountController.kt`, `MovementBatch.kt`,
  `TransferSubscription.kt` (`Flow<Transfer>`).
- Pruebas: `GraphQlTest` (N+1 contado con estadísticas, suscripción con `GraphQlTester`).

**Ideas de ejercicios:**

- 🟢 Consulta `account(id)` con sus movimientos.
- 🟡 Mapear `String!` frente a `String` a tipos de Kotlin y qué pasa si el resolver devuelve `null`.
- 🟠 Eliminar el N+1 con `@BatchMapping` y demostrarlo contando sentencias.
- 🟠 Paginación por cursor (*connections*).
- 🔴 Límite de complejidad de consulta contra consultas abusivas.
- 🎤 ¿GraphQL o REST para una app móvil? Argumentos con números.

**⚡ Panel del Banco:** API GraphQL de cuentas y movimientos con paginación, suscripción a transferencias en vivo
y una prueba de rendimiento que compara la consulta con y sin *batch*.

[↑ Volver al índice](#índice)

### `observability` — Trazas, métricas y logs

**Temas:** OpenTelemetry (API, SDK, agente); Micrometer Observation en Spring Boot; propagación de contexto entre
corrutinas (`asContextElement`, `KotlinContextElement`), Reactor y gRPC; logs estructurados con `traceId`;
métricas con dimensiones razonables; exportador en memoria para pruebas.

**Código:**

- `Tracing.kt` (`suspend fun <T> span(name, block)`), `ContextPropagation.kt` (el contexto que se pierde y cómo
  no perderlo), `Metrics.kt` (contador y histograma de transferencias), `logback-spring.xml` con JSON.
- Pruebas: `TracingTest` con `InMemorySpanExporter`: un `launch` sin el elemento de contexto rompe la traza
  (falla a propósito con la versión ingenua).

**Ideas de ejercicios:**

- 🟢 Un *span* alrededor de una función `suspend` con atributos del dominio.
- 🟡 Demostrar que `withContext(Dispatchers.IO)` conserva la traza y un `GlobalScope.launch` no.
- 🟡 Histograma de latencia de transferencias con *buckets* elegidos a propósito.
- 🟠 Propagar la traza de Kafka (cabeceras) del productor al consumidor.
- 🟠 Cardinalidad: por qué no usar el `accountId` como dimensión de una métrica.
- 🔴 Una traza que cruza HTTP → Kafka → gRPC con los tres *spans* encadenados, verificada en la prueba.
- 🎤 ¿Qué diferencia hay entre una métrica, un log y una traza, y cuándo usar cada una?

**⚡ Dónde se va el tiempo:** instrumentar la transferencia de `13-spring-api` (copia mínima) y encontrar, con
trazas, el paso lento inyectado a propósito; dejar el *dashboard* de Grafana versionado en el repo.

[↑ Volver al índice](#índice)

### `saga` — Sagas y compensaciones

**Temas:** transacciones distribuidas sin 2PC; la saga **orquestada** (la coreografía está en
`14 · choreography`); pasos con compensación; idempotencia de cada paso; *timeouts* y estados intermedios; la saga
como máquina de estados con `sealed class`; persistir y reanudar al orquestador.

**Código:**

- `TransferSaga.kt` (estados `Started`, `Debited`, `Credited`, `Compensating`, `Completed`, `Failed`),
  `SagaOrchestrator.kt` (corrutinas + Kafka), `BankA.kt`/`BankB.kt` (dos servicios simulados).
- Pruebas: `SagaTest`: fallo en el crédito dispara la compensación del débito; reinicio del orquestador a mitad.

**Ideas de ejercicios:**

- 🟢 La máquina de estados con transiciones válidas en un `when` exhaustivo.
- 🟡 Compensación idempotente: ejecutarla dos veces deja el mismo saldo.
- 🟠 *Timeout* del banco destino y decisión de compensar o reintentar.
- 🟠 La transferencia de `14 · choreography` (copia mínima) orquestada: añadir el mismo paso de control de riesgo en las dos y
  comparar cuál se prueba, se depura y se cambia mejor.
- 🔴 Persistir el estado de la saga y reanudarla tras matar el proceso.
- 🎤 ¿Por qué no usar 2PC entre dos bancos?

**⚡ Transferencia interbancaria:** saga orquestada entre dos servicios con Kafka, compensación, reanudación tras
caída y trazas que muestran cada paso.

[↑ Volver al índice](#índice)

### Candidatas para ampliar `15-distributed`

Todas son de código abierto o tienen emulador local, y se prueban con Testcontainers o con un entorno en memoria.
Recomendadas, en orden (cada una sería una lección completa con 40 ejercicios y su ⚡):

| # | Tecnología | Lección | Qué enseña | Cómo corre en local | Encaje con los casos |
|---|---|---|---|---|---|
| 1 | Temporal | `workflows` | Workflows durables: el código del orquestador sobrevive a caídas; actividades con reintentos, *timers*, `signal`/`query`, versionado de workflows; SDK de Java desde Kotlin (⚠️ soporte de corrutinas) | `temporal server start-dev` o su imagen ⚠️; pruebas con `TestWorkflowEnvironment` en memoria y tiempo saltado | La saga interbancaria de `saga` reescrita como workflow: comparar lo que se deja de escribir a mano |
| 2 | etcd | `coordination` | Elección de líder, *locks* con *lease*, *fencing tokens*, `watch`; por qué un *lock* en Valkey no basta; consenso Raft visto desde el cliente | Imagen oficial (uno o tres nodos en compose); cliente jetcd ⚠️ | Un solo *relay* del outbox activo entre tres instancias, y la prueba del *lock* que expira a mitad de un pago |
| 3 | YugabyteDB (o CockroachDB ⚠️ licencia) | `distributedsql` | SQL distribuido compatible con PostgreSQL: transacciones serializables y reintentos por `40001`, réplicas, nodo caído, latencia por región simulada | Imagen de un nodo o tres en compose; JDBC de PostgreSQL | El ledger de doble partida sobre tres nodos, con un `retry {}` en corrutinas y la prueba de que sigue cuadrando con un nodo apagado |
| 4 | Pact | `contracts` | Contratos dirigidos por el consumidor, para HTTP y para mensajes (Kafka); verificación en el proveedor; *pact broker* y `can-i-deploy` | Pact JVM con JUnit 5; `pact-broker` en Docker | El contrato entre un cliente Ktor y la API de transferencias (copia mínima) y entre productor y consumidor de `TransferCompleted` |
| 5 | Toxiproxy | `chaos` | Fallos de red a propósito: latencia, *jitter*, cortes, ancho de banda, conexiones a medias; verificar *timeouts*, reintentos y *circuit breakers* | `ToxiproxyContainer` de Testcontainers | gRPC, Kafka y la saga con la red rota: cada prueba nombra el fallo que inyecta y la garantía que comprueba |

Otras que también caben, si se prefiere alguna de estas:

| Tecnología | Qué enseña | Comentario |
|---|---|---|
| Consul | Descubrimiento de servicios, *health checks*, configuración en KV | Licencia BSL desde 2023 (uso libre para esto); se solapa con lo que da Kubernetes |
| Hazelcast | Mapas distribuidos, *near cache*, CP subsystem (locks linealizables) | Encaja con `19 · lincheck`; embebido en la prueba, sin Docker |
| Apache Pekko | Actores, *cluster sharding*, persistencia de actores | Fork Apache 2 de Akka; API de Java desde Kotlin, algo forzada con corrutinas |
| Dapr | *Building blocks* (estado, pub/sub, *bindings*) detrás de un *sidecar* | Útil para comparar con hacerlo a mano; añade mucho Docker |
| Emuladores de bases en la nube | DynamoDB Local, emulador de Spanner, emulador de Firestore | Mejor como ejercicios dentro de `distributedsql` que como lección |

[↑ Volver al índice](#índice)

## 16 · `16-performance` — Rendimiento en la JVM

**Objetivo:** medir en lugar de opinar. Cada mito de rendimiento de Kotlin se convierte en un *benchmark* con su
resultado anotado. **Build:** un módulo con paquetes (como `02-coroutines`), salvo `nativeimage`, que es un
subproyecto con GraalVM.

[↑ Volver al índice](#índice)

### `jmh` — Benchmarks con kotlinx-benchmark

**Temas:** por qué `measureTimeMillis` miente (JIT, *warmup*, eliminación de código muerto); JMH desde Kotlin
(`@State`, `@Benchmark`, `Blackhole`); kotlinx-benchmark y su configuración en Gradle; leer los resultados (error,
modos, percentiles); comparar con significancia.

**Código:** `Benchmarks.kt` (parseo de ticks: `split` frente a regex frente a parser a mano),
`NaiveTiming.kt` (la medición ingenua que da un resultado falso), `build.gradle.kts` con el bloque `benchmark`.

**Ideas de ejercicios:**

- 🟢 Primer *benchmark* con `@Benchmark` y su `Blackhole`.
- 🟡 Demostrar la eliminación de código muerto con un *benchmark* que «tarda 0 ns».
- 🟡 `@Param` para medir con 10, 1 000 y 100 000 ticks.
- 🟠 `String.format` frente a plantillas frente a `buildString` para formatear montos.
- 🔴 Detectar un resultado que cambia con la forma del perfil (megamórfico frente a monomórfico).
- 🎤 ¿Por qué un *benchmark* sin *warmup* no sirve?

**⚡ Parser más rápido:** acelerar el parser de `ticks.json` (copia mínima) al menos 3× con *benchmarks* que lo
demuestren y sin romper las pruebas de corrección.

[↑ Volver al índice](#índice)

### `allocation` — Lo que cuesta cada construcción de Kotlin

**Temas:** *boxing* de `Int?` y genéricos; `value class` (cuándo se *boxea*); lambdas `inline` frente a no
`inline`; `Sequence` frente a `List` (cuándo gana cada una); `data class` grandes y `copy`; `vararg` y *spread*;
`lazy`; el costo real de `?.let`.

**Código:** un *benchmark* por construcción en `allocation/`, con `-prof gc` para contar asignaciones, y
`Findings.md` con los resultados medidos y la versión de JVM.

**Ideas de ejercicios:**

- 🟢 `List<Int>` frente a `IntArray` para sumar un millón de precios.
- 🟡 `value class Cents(val v: Long)` en una `List<Cents>`: ¿se *boxea*? Medirlo.
- 🟡 `Sequence` gana con `first { }` sobre un millón y pierde con `map` sobre diez: demostrarlo.
- 🟠 Una lambda no `inline` capturando variables: asignaciones por llamada.
- 🔴 Reducir a cero las asignaciones del cálculo de P&L en el camino caliente.
- 🎤 ¿`value class` es gratis? ¿Cuándo no?

**⚡ Mitos de Kotlin:** diez afirmaciones comunes («`let` es lento», «`data class` es pesada», «`Sequence` siempre
es mejor»…) cada una con *benchmark*, resultado y veredicto.

[↑ Volver al índice](#índice)

### `profiling` — JFR, async-profiler y *flame graphs*

**Temas:** Java Flight Recorder (eventos, `jfr print`, JMC); async-profiler (CPU, asignaciones, *locks*, *wall
clock*); *flame graphs* y cómo leerlas con corrutinas (los marcos de `invokeSuspend`); perfilar desde Gradle y
desde IntelliJ.

**Código:** `HotPath.kt` (un servicio con tres problemas plantados: regex compilada en cada llamada, *lock*
contendido, asignación excesiva), `Profile.kt` (lanza la carga), scripts para grabar con JFR y async-profiler.

**Ideas de ejercicios:**

- 🟢 Grabar 30 s con JFR y encontrar el método más caliente.
- 🟡 *Flame graph* de asignaciones y encontrar la regex recompilada.
- 🟠 Contención de *locks*: encontrar el `synchronized` que frena y reemplazarlo por `Mutex` o *lock striping*.
- 🟠 Leer una *flame graph* con corrutinas suspendidas: qué aparece y qué no.
- 🎤 ¿Qué diferencia hay entre perfilar *CPU* y *wall clock*?

**⚡ Caza de problemas:** un servicio con cinco problemas de rendimiento ocultos; encontrarlos solo con el perfilador
y documentar cada uno con su *flame graph* antes y después.

[↑ Volver al índice](#índice)

### `nativeimage` — GraalVM Native Image

**Temas:** compilación AOT; el mundo cerrado (reflexión, recursos, *proxies*); Spring AOT y las *hints*; Ktor
nativo; kotlinx-serialization sin reflexión; tiempo de arranque, memoria y *throughput* frente a la JVM (medidos);
cuándo vale la pena.

**Código:** subproyectos `springnative` (copia mínima de la API de `09 · boot`) y `ktornative`, con un script que
mide arranque y memoria de cada uno en JVM y en nativo.

**Ideas de ejercicios:**

- 🟢 Compilar la app de Ktor a nativo y medir el arranque.
- 🟡 Una clase cargada por reflexión que falla en nativo y su `RuntimeHints`.
- 🟠 *Throughput* sostenido: ¿cuándo gana de nuevo la JVM con JIT?
- 🔴 Reducir el tamaño del binario y explicar qué se quitó.
- 🎤 ¿Cuándo elegirías Native Image para un servicio?

**⚡ Tabla de decisión:** la misma API en JVM, JVM con CDS/CRaC (⚠️ disponibilidad) y nativo, con arranque,
memoria, *throughput* y tiempo de build medidos.

[↑ Volver al índice](#índice)

## 17 · `17-native` — Kotlin fuera de la JVM

**Objetivo:** ver qué es Kotlin sin la JVM: memoria, interop con C y WebAssembly. **Build:** fuera del composite
(como `12-android`), un proyecto multiplataforma con *targets* `macosArm64`, `linuxX64`, `wasmWasi` y `jvm` para
comparar.

[↑ Volver al índice](#índice)

### `knative` — CLI en Kotlin/Native

**Temas:** *targets* y binarios; el modelo de memoria actual (GC concurrente, sin `freeze`); corrutinas en Native;
kotlinx-io para archivos; el mismo código común en JVM y Native.

**Código:** `commonMain/Reconcile.kt` (conciliación del Banco: lee extracto y ledger, reporta diferencias),
`nativeMain/Main.kt`, `jvmMain/Main.kt`; pruebas comunes en `commonTest`.

**Ideas de ejercicios:**

- 🟢 Compilar el CLI y comparar tamaño y arranque con el jar.
- 🟡 Leer argumentos y archivos con kotlinx-io en código común.
- 🟠 Corrutinas en Native: procesar archivos en paralelo y medir.
- 🎤 ¿Qué pasó con `freeze` y el modelo de memoria viejo?

**⚡ Conciliador nativo:** el CLI de conciliación completo, con el mismo conjunto de pruebas pasando en JVM y Native.

[↑ Volver al índice](#índice)

### `cinterop` — Llamar a C

**Temas:** `cinterop` y archivos `.def`; punteros, `memScoped`, `CPointer`, `StableRef`; liberar memoria a mano;
*callbacks* de C a Kotlin.

**Código:** una librería C mínima en el repo (cálculo de checksum de un extracto) y su envoltorio Kotlin seguro.

**Ideas de ejercicios:**

- 🟢 Llamar a una función de C que suma dos números.
- 🟡 Pasar un arreglo de bytes a C con `memScoped` y `refTo`.
- 🟠 Un *callback* de C a una lambda de Kotlin con `StableRef`.
- 🔴 Detectar una fuga de memoria y corregirla.
- 🎤 ¿Cómo se compara con JNI o con la API de memoria externa de Java (FFM)?

**⚡ Checksum en C:** envoltorio idiomático (`use`, sin punteros en la API pública) sobre la librería C, con pruebas
y un *benchmark* contra la versión en Kotlin puro.

[↑ Volver al índice](#índice)

### `wasm` — Kotlin/Wasm

**Temas:** `wasmWasi` frente a `wasmJs`; correr con un *runtime* WASI (⚠️ cuál, según lo que soporte Gradle); qué
de la stdlib está disponible; tamaño del binario; interop con JavaScript en `wasmJs`.

**Código:** la lógica de velas del Mercado compilada a Wasm, ejecutada con el *runtime* y comparada con JVM.

**Ideas de ejercicios:**

- 🟢 Compilar a `wasmWasi` y correr las pruebas comunes.
- 🟡 Llamar desde JavaScript a una función exportada (`@JsExport` en `wasmJs`).
- 🟠 Medir el tamaño del binario y qué lo hace crecer.
- 🎤 ¿Para qué usarías Kotlin/Wasm en el backend?

**⚡ Velas en tres runtimes:** el mismo cálculo de velas en JVM, Native y Wasm, con tabla de tiempos y tamaños.

[↑ Volver al índice](#índice)

## 18 · `18-ai` — Kotlin con IA

**Objetivo:** usar IA desde Kotlin en dos bloques. **Modelos de lenguaje** (`llmclient`, `springai`, `rag`, `agents`,
`mcp`): integrar un LLM en un servicio de forma que se pueda probar y sin riesgos, y darle contexto propio con RAG.
**Aprendizaje automático en la JVM** (`ml`, `deeplearning`): preparar datos, entrenar, evaluar y servir modelos
propios sobre los casos (movimientos anómalos en el Banco, precios anómalos en el Mercado), sin salir a Python salvo para comparar.

**Reglas:** las pruebas nunca llaman a un modelo de lenguaje real; usan un servidor falso (Ktor `MockEngine` o un
`testApplication` que imita la API). La demo real lee la clave de una variable de entorno y no hay claves en el repo.
Los modelos propios se entrenan en las pruebas con semilla fija y datos generados (como `datagen`), y las pruebas
comprueban umbrales (AUC ≥ x, *recall*@5 ≥ y), no números exactos.

**Build:** un subproyecto por lección; `rag` necesita pgvector en Docker y `deeplearning` baja el motor nativo de DJL.

[↑ Volver al índice](#índice)

### `llmclient` — Un cliente HTTP a mano

**Temas:** la API de chat por HTTP con Ktor client; *streaming* (SSE) como `Flow<String>`; *tool calling* con
esquemas JSON generados desde `@Serializable`; reintentos y límites de tasa; costo en *tokens*.

**Código:** `ChatClient.kt` (interfaz genérica, independiente del proveedor), `Streaming.kt`, `Tools.kt`
(`inline fun <reified T> toolSchema()`), `FakeLlm.kt` (servidor falso para pruebas).

**Ideas de ejercicios:**

- 🟢 Una pregunta y su respuesta contra el modelo falso.
- 🟡 *Streaming* token a token con cancelación al llegar a N caracteres.
- 🟡 Generar el esquema JSON de una herramienta desde un `data class`.
- 🟠 *Tool calling*: el modelo pide `getBalance(accountId)` y la respuesta vuelve al modelo.
- 🔴 Reintentos con `Retry-After` y presupuesto máximo de *tokens* por petición.
- 🎤 ¿Cómo pruebas de forma determinista algo que es no determinista?

**⚡ Asistente del ledger:** responde preguntas en lenguaje natural sobre los movimientos del Banco usando
herramientas tipadas (saldo, movimientos por fecha, transferencias), con pruebas sobre el modelo falso.

[↑ Volver al índice](#índice)

### `springai` — Spring AI

**Temas:** `ChatClient` de Spring AI desde Kotlin; *prompts* con plantillas; salida estructurada a `data class`;
herramientas como funciones de Spring; *advisors*; memoria de conversación. (Los *embeddings* y la búsqueda vectorial
van en [`rag`](#rag--recuperación-aumentada-rag).)

**Código:** `AssistantApp.kt`, `LedgerTools.kt`, `CostAdvisor.kt`, pruebas con un modelo falso.

**Ideas de ejercicios:**

- 🟢 Salida estructurada: el modelo devuelve un `TransferRequest` validado.
- 🟡 Una herramienta que consulta el ledger y otra que la usa.
- 🟠 Un *advisor* que registra *tokens* y costo por petición y corta al pasar un presupuesto.
- 🎤 ¿Qué validas antes de ejecutar una acción que propuso un modelo?

**⚡ Conciliación asistida:** el modelo propone emparejamientos entre extracto y ledger y el código los valida
contra reglas deterministas antes de aceptarlos.

[↑ Volver al índice](#índice)

### `rag` — Recuperación aumentada (RAG)

**Temas:** qué es RAG y cuándo no hace falta; *chunking* (por tamaño con solapamiento, por estructura del documento);
*embeddings* (un modelo ONNX local ⚠️ frente a la API del proveedor); el almacén vectorial: primero un índice en
memoria a mano para entenderlo, luego pgvector (distancia coseno, índices HNSW e IVFFlat); búsqueda híbrida (texto
completo de PostgreSQL con `tsvector` + vectores, *reciprocal rank fusion*); *reranking*; filtros por metadatos;
citar las fuentes; evaluar la recuperación (*recall*@k, MRR) con un conjunto dorado; RAG con Spring AI
(`VectorStore`, `QuestionAnswerAdvisor`) frente a hecho a mano.

**Código:**

- `Chunker.kt`, `Embedder.kt` (interfaz + `OnnxEmbedder` + `HashingEmbedder` determinista para pruebas),
  `InMemoryVectorIndex.kt` (coseno por fuerza bruta), `PgVectorStore.kt`, `HybridSearch.kt`, `RagPipeline.kt`,
  `RetrievalEval.kt`.
- Corpus ficticio en el repo: el manual del Banco (comisiones, límites, plazos, políticas) en Markdown y las
  descripciones de los movimientos.
- Pruebas: `RetrievalEvalTest` (*recall*@5 mínimo sobre el conjunto dorado), `PgVectorStoreTest` (Testcontainers
  con la imagen de pgvector), `RagPipelineTest` con el modelo falso: la respuesta cita los fragmentos recuperados.

**Ideas de ejercicios:**

- 🟢 Similitud coseno y *top-k* a mano sobre `FloatArray`.
- 🟢 *Chunker* por tamaño con solapamiento, con una prueba de propiedades: no se pierde ningún carácter.
- 🟡 *Chunker* por encabezados de Markdown frente al de tamaño: medir *recall*@5.
- 🟡 Índice HNSW en pgvector frente a búsqueda exacta: latencia y *recall* medidos.
- 🟠 Búsqueda híbrida con RRF y una consulta con un número de cuenta que los vectores solos no encuentran.
- 🟠 Filtrar por metadatos (fecha, cuenta) antes o después de la búsqueda vectorial: qué cambia en los resultados.
- 🔴 Evaluación automática que hace fallar `check` si el *recall*@5 baja de un umbral al cambiar el *chunker*.
- 🎤 ¿RAG o *fine-tuning*? ¿Y si el contexto del modelo es enorme?

**⚡ Manual del Banco con fuentes:** preguntas sobre las políticas respondidas con citas a los fragmentos, búsqueda
híbrida, evaluación con conjunto dorado y una prueba de que una pregunta sin respuesta en el corpus devuelve «no lo
sé» (con el modelo falso).

[↑ Volver al índice](#índice)

### `agents` — Agentes con Koog

**Temas:** el framework de agentes de JetBrains para Kotlin; estrategias y grafos de pasos; herramientas; memoria;
límites (iteraciones, costo); pruebas de agentes con respuestas guionadas.

**Código:** `ReconciliationAgent.kt` (un agente que investiga una diferencia de conciliación), pruebas con un
modelo guionado.

**Ideas de ejercicios:**

- 🟢 Un agente con una sola herramienta.
- 🟡 Límite de iteraciones y qué devuelve al alcanzarlo.
- 🟠 Agente con dos herramientas y un plan verificado en la prueba.
- 🎤 ¿Agente o flujo fijo? ¿Cuándo cada uno?

**⚡ Investigador de diferencias:** un agente que, dada una diferencia de conciliación, consulta movimientos y
tipos de cambio y explica la causa, con la ruta de herramientas verificada por las pruebas.

[↑ Volver al índice](#índice)

### `mcp` — Un servidor MCP en Kotlin

**Temas:** Model Context Protocol; el SDK de Kotlin; herramientas, recursos y *prompts*; transporte stdio y HTTP;
autorización; probar el servidor con un cliente MCP en la misma prueba.

**Código:** `LedgerMcpServer.kt` (herramientas `getBalance`, `listMovements`; recurso `ledger://accounts`),
`Main.kt` (stdio), pruebas con el cliente del SDK.

**Ideas de ejercicios:**

- 🟢 Una herramienta `getBalance` y su prueba con el cliente.
- 🟡 Un recurso con la lista de cuentas.
- 🟠 Herramienta de solo lectura frente a una que modifica: confirmación y permisos.
- 🎤 ¿Qué ventaja tiene MCP frente a exponer la API REST directamente al modelo?

**⚡ Ledger por MCP:** servidor MCP de solo lectura sobre el ledger, con transporte stdio y HTTP, y pruebas que lo
recorren completo con el cliente del SDK.

[↑ Volver al índice](#índice)

### `ml` — Aprendizaje automático clásico en la JVM

**Temas:** Kotlin DataFrame (leer CSV, limpiar, agrupar, esquema tipado generado) y Kandy para gráficos; *features*
a partir de los movimientos; separar entrenamiento, validación y prueba sin fuga de datos (por tiempo, no al azar);
modelos clásicos con Tribuo o Smile ⚠️ (regresión logística, árboles, *gradient boosting*, *isolation forest*);
métricas con clases desbalanceadas (precisión, *recall*, F1, AUC, matriz de confusión) y elegir el umbral por costo;
guardar, versionar y servir el modelo desde Ktor; Multik para el álgebra.

**Código:**

- `cases/AnomalyData.kt` (generador con semilla de movimientos con un 1 % de anomalías plantadas), `Features.kt`,
  `Training.kt`, `Evaluation.kt`, `TickAnomalies.kt` (picos plantados en los ticks del Mercado),
  `ScoringServer.kt` (Ktor).
- Pruebas: AUC por encima de un umbral con semilla fija; una prueba que falla si una *feature* mira el futuro;
  el modelo guardado y vuelto a cargar da las mismas predicciones.

**Ideas de ejercicios:**

- 🟢 Cargar los movimientos (copia mínima) en un DataFrame y resumirlos por cuenta.
- 🟢 Gráfico con Kandy de montos por día y cuenta.
- 🟡 *Features*: monto frente a la media de la cuenta, hora del día, moneda distinta de la habitual.
- 🟡 Separación temporal frente a aleatoria: demostrar la fuga con números.
- 🟠 Regresión logística con clases desbalanceadas: pesos frente a *undersampling*, curva precisión-*recall*.
- 🟠 *Isolation forest* sobre los ticks para detectar los picos plantados.
- 🔴 Regresión logística a mano con descenso de gradiente sobre Multik y comparación con la de la librería.
- 🎤 Un 99 % de exactitud con un 1 % de anomalías: ¿es un buen modelo?

**⚡ Detector de anomalías:** de punta a punta (datos → *features* → entrenamiento → evaluación → modelo versionado →
*endpoint* de *scoring* en Ktor con latencia medida), con el umbral elegido por el costo de un falso positivo frente
a una anomalía no detectada.

[↑ Volver al índice](#índice)

### `deeplearning` — Redes neuronales con DJL y ONNX

**Temas:** DJL (Deep Java Library) con el motor de PyTorch ⚠️ (binarios nativos, soporte arm64); tensores
(`NDArray`); entrenar una red pequeña con `Trainer` (épocas, *loss*, *early stopping*); reproducibilidad con semillas;
inferencia con ONNX Runtime de un modelo entrenado en Python (el reparto habitual en producción); modelos
preentrenados (el *tokenizer* y el modelo de *embeddings* que usa `rag`); lotes de inferencia con corrutinas;
qué pasó con KotlinDL ⚠️ (sin desarrollo activo).

**Código:** `Tensors.kt`, `AnomalyMlp.kt`, `TrainLoop.kt`, `OnnxInference.kt` (modelo pequeño bajado con *checksum*,
con sus salidas esperadas en un JSON del repo), `BatchedScoring.kt`.

**Ideas de ejercicios:**

- 🟢 Operaciones con `NDArray` y su equivalente a mano sobre `FloatArray`.
- 🟡 Entrenar un MLP con las *features* de `ml` y compararlo con la regresión logística.
- 🟡 *Early stopping* con el conjunto de validación y la curva de *loss* con Kandy.
- 🟠 Inferencia ONNX de un modelo exportado desde Python, con una prueba de equivalencia contra las salidas esperadas.
- 🟠 Lotes dinámicos con corrutinas y `Channel`: *throughput* frente a latencia p99, medidos.
- 🔴 Previsión de ticks con una red recurrente pequeña y una prueba de que no le gana a un modelo ingenuo (y por qué).
- 🎤 ¿Entrenar en la JVM, o entrenar en Python e inferir en la JVM?

**⚡ Scoring en producción:** el detector de anomalías como red exportada a ONNX y servida desde Ktor con lotes
dinámicos, métricas de latencia y un *shadow mode* que compara cada predicción con el modelo clásico de `ml`.

[↑ Volver al índice](#índice)

## 19 · `19-concurrency-lab` — Laboratorio de concurrencia

**Objetivo:** entender la concurrencia por debajo de las corrutinas y verificarla en serio. **Build:** un módulo
con paquetes; atomicfu ya está fijado en `02-coroutines`.

[↑ Volver al índice](#índice)

### `jmm` — El modelo de memoria

**Temas:** *happens-before*; `@Volatile` en Kotlin; `AtomicInteger` frente a atomicfu; *data races* reproducibles;
publicación segura de objetos; `lazy` y sus modos (`SYNCHRONIZED`, `PUBLICATION`, `NONE`).

**Código:** `Races.kt` (carreras plantadas que fallan de verdad en bucles de estrés), `Publication.kt`,
`LazyModes.kt`.

**Ideas de ejercicios:**

- 🟢 Un contador sin sincronizar que pierde incrementos, y su versión con `AtomicLong`.
- 🟡 Bandera sin `@Volatile` que nunca se ve en otro hilo (cuándo pasa y cuándo no).
- 🟠 Doble chequeo (*double-checked locking*) en Kotlin y por qué `lazy` ya lo hace.
- 🎤 ¿Qué garantiza `@Volatile` y qué no?

**⚡ Saldo concurrente:** una cuenta con depósitos y retiros desde 100 hilos, en cuatro versiones (ingenua,
`synchronized`, atómica, `Mutex`), con la carrera de la ingenua demostrada.

[↑ Volver al índice](#índice)

### `lockfree` — Estructuras sin locks

**Temas:** CAS y bucles de reintento; pila de Treiber; cola de Michael-Scott; el problema ABA; atomicfu en
estructuras propias; cuándo lock-free no es más rápido (medido).

**Código:** `TreiberStack.kt`, `MsQueue.kt`, `Aba.kt` (demostración), *benchmarks* contra
`ConcurrentLinkedQueue` y una cola con `Mutex`.

**Ideas de ejercicios:**

- 🟡 Pila de Treiber con atomicfu.
- 🟠 Cola de Michael-Scott y prueba de estrés.
- 🔴 Reproducir ABA y corregirlo con un contador de versión.
- 🎤 ¿Lock-free significa más rápido?

**⚡ Libro de órdenes sin locks:** el lado de compras de un libro de órdenes con una estructura lock-free,
verificada con Lincheck (lección siguiente) y medida contra la versión con `Mutex`.

[↑ Volver al índice](#índice)

### `lincheck` — Verificar linealizabilidad

**Temas:** qué es linealizabilidad; Lincheck (modo de estrés y *model checking*); escribir el modelo secuencial;
leer el informe de un fallo; probar estructuras con corrutinas.

**Código:** pruebas Lincheck para las estructuras de `lockfree` y para una caché con un bug sutil plantado.

**Ideas de ejercicios:**

- 🟢 Prueba Lincheck de un contador atómico.
- 🟡 Encontrar con Lincheck el bug de la caché que pasa todas las pruebas normales.
- 🟠 Lincheck sobre un `Channel` propio.
- 🎤 ¿Por qué una prueba de estrés puede pasar mil veces y aun así haber un bug?

**⚡ Bug invisible:** una implementación de cuenta con un bug de concurrencia que ninguna prueba unitaria detecta;
encontrarlo con Lincheck, explicarlo con el informe y corregirlo.

[↑ Volver al índice](#índice)

### `persistent` — Colecciones persistentes y CRDTs

**Temas:** inmutabilidad estructural; kotlinx-collections-immutable (`persistentListOf`, `mutate`); compartir
estado sin locks con `AtomicReference` + colección persistente; CRDTs básicos (G-Counter, PN-Counter, LWW-Register,
OR-Set) para réplicas que convergen.

**Código:** `Persistent.kt`, `Snapshotting.kt`, `crdt/` (`GCounter`, `PNCounter`, `OrSet`) con pruebas de
propiedades (conmutativa, asociativa, idempotente).

**Ideas de ejercicios:**

- 🟢 `persistentListOf` frente a `toList()` para copias baratas.
- 🟡 Estado compartido con `AtomicReference<PersistentMap>` y `updateAndGet`.
- 🟠 PN-Counter de saldos entre tres réplicas que convergen en cualquier orden.
- 🔴 OR-Set con pruebas de propiedades sobre órdenes de mensajes aleatorios.
- 🎤 ¿Cuándo un CRDT reemplaza a una base de datos central?

**⚡ Saldos replicados:** tres réplicas del saldo de una cuenta que reciben operaciones en distinto orden y con
duplicados, y convergen; pruebas de propiedades con miles de órdenes aleatorios.

[↑ Volver al índice](#índice)

## Proyectos 🐉 que cruzan secciones

### 🐉 Mercado de punta a punta

Ticks por Kafka (`14 · kafka`) → velas y libro de órdenes con estructura lock-free verificada (`19`) → servicio gRPC
con *streaming* de ejecuciones (`15 · grpc`) → trazas de punta a punta (`15 · observability`) → *benchmark* del
camino caliente con objetivo de latencia p99 (`16 · jmh`). **Entrega:** compose con todo, prueba de carga y un
informe con las mediciones.

[↑ Volver al índice](#índice)

### 🐉 Banco auditable

Ledger con *event sourcing* (`14 · eventsourcing`) + outbox e inbox (`14 · outbox`, `14 · inbox`) → transferencia
interbancaria con saga (`15 · saga`) → saldos replicados con CRDT para la vista de lectura (`19 · persistent`) →
asistente que responde sobre el ledger por MCP (`18 · mcp`) y sobre el manual con RAG (`18 · rag`), y *scoring* de
riesgo en cada transferencia (`18 · ml`). **Entrega:** pruebas que matan servicios a mitad de una transferencia y
comprueban que el ledger cuadra al final.

[↑ Volver al índice](#índice)

## Alternativas

Si alguna sección no convence, estas pueden ocupar su número:

| Alternativa | Lecciones posibles | Comentario |
|---|---|---|
| `security` | Spring Security a fondo, OAuth2/OIDC, criptografía con la JCA desde Kotlin, OWASP en APIs Kotlin | Parte ya está en `13-spring-api/mvc` |
| `cli` | Clikt, scripts `.main.kts` avanzados, distribución (jlink, jpackage, nativo) | Se cruza con `08 · packaging` y `17` |
| `cloud` | Docker multietapa, Kubernetes (sondas, *graceful shutdown* con corrutinas), *serverless* | Más infraestructura que Kotlin |
| `algorithms` | Estructuras de datos y programación competitiva en Kotlin idiomático | Muy útil para `25-interview` |

[↑ Volver al índice](#índice)

## Pendiente de decidir

1. Qué secciones entran y si alguna se reemplaza por una alternativa.
2. El orden de la fase E (la tabla de arriba es una sugerencia).
3. `18-ai`: si entra, con qué proveedor corre la demo real (las pruebas no dependen de ninguno); si sus siete
   lecciones se parten en dos secciones (LLMs y ML), y Tribuo (Apache 2) o Smile (GPL desde la 3.0 ⚠️).
4. `17-native`: qué *targets* (¿solo el de la máquina, o también `linuxX64` en contenedor?).
5. Puertos: Kafka 29092, observabilidad 24317/24318 y 23000, RabbitMQ 25672/25673, Artemis 26161/28161, ElasticMQ
   29324, Pub/Sub 28085, pgvector 25433 (los de RabbitMQ y Artemis no siguen la convención de la decisión 19).
6. Si las secciones 14–15 reusan el ledger de `13-spring-api` como copia mínima (decisión 22) o arman uno propio.
7. `14-messaging` (ocho lecciones, con `kafka` y `springkafka` ya fundidas): ElasticMQ o LocalStack para SQS;
   Debezium embebido o con Kafka Connect;
   si entra alguna de las [candidatas extra](#candidatas-extra-para-14-messaging) (NATS, MQTT, Valkey Streams…).
8. Qué [candidatas de `15-distributed`](#candidatas-para-ampliar-15-distributed) entran (recomendadas, en orden:
   Temporal, etcd, YugabyteDB, Pact, Toxiproxy).

[↑ Volver al índice](#índice)
