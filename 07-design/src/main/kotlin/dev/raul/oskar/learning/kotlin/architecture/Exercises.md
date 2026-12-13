# Ejercicios: hexagonal + DDD (architecture)

<!-- toc -->
## Índice

- [Ejercicios: hexagonal + DDD (architecture)](#ejercicios-hexagonal--ddd-architecture)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `architecture` · **Dónde se resuelven:** `architecture/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../architecture/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 07-design test --tests '*.architecture.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección: el dominio (`AccountId`, `Account`, `AccountStatus`, `AccountEvent`, `AccountRepository`,
> `Outbox`, `EventPublisher`, `ConcurrentModification`, `MatchingEngine`, `Trade`, `TradeSink`), la aplicación
> (`TransferUseCase`, `OutboxRelay`), los adaptadores (`InMemoryAccountRepository`, `JdbcAccountRepository`,
> `InMemoryOutbox`, `InMemoryTradeSink`, `IdempotentConsumer`) y la regla (`violations`, `kotlinSources`,
> `forbiddenInDomain`); el caso de la sección (`cases`: `Money`, `Order`, `Side`). Los adaptadores JDBC prueban contra H2
> en memoria (sin Docker), como `JdbcAccountRepositoryTest`. Si tu ejercicio agrega un paquete de dominio en
> `practice/`, sométele la regla de dependencias. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 12, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es una arquitectura hexagonal y qué gana?** Una respuesta con la lección.
- Firma: un comentario con el dibujo (en texto) de los paquetes de la lección: dominio en el centro, puertos
  (`AccountRepository`, `Outbox`, `TradeSink`), adaptadores afuera; y una prueba que corre `TransferUseCase` con el
  adaptador en memoria y con el JDBC
- Casos: los dos dan los mismos saldos. Responde: el dominio no depende de la infraestructura (la infraestructura
  depende del dominio); se prueba sin base, se cambia la base sin tocar las reglas.

**02 🟢 Un `value class` más.** `EntryId`.
- Firma: `@JvmInline value class EntryId(val value: Long)` con validación (positivo)
- Casos: `EntryId(0)` lanza; una función que recibe `(AccountId, EntryId)` no acepta los argumentos al revés (anota el
  error de compilación en un comentario).

**03 🟢 Un evento nuevo.** `Unfrozen`.
- Firma: agrega `AccountEvent.Unfrozen` y `Account.unfreeze()` en una copia del agregado
- Casos: descongelar una abierta no emite nada; una congelada emite `Unfrozen` y vuelve a admitir débitos. Cada `when`
  sobre `AccountEvent` que tengas deja de compilar hasta cubrirlo.

**04 🟢 La regla de dependencias.** Romperla a propósito.
- Firma: un archivo de prueba (texto en la prueba, no en `src/main`) de dominio que importa `java.sql.Connection`
- Casos: `violations` lo marca; agrega `kotlinx.serialization` a `forbiddenInDomain` (en una copia) y comenta si un
  dominio debería poder anotar sus clases para serializar.

**05 🟢 Invariantes en el agregado.** Un límite de débito.
- Firma: un `Account` con `dailyDebitLimit` que rechaza débitos que superan el límite del día (con `check`)
- Casos: debajo pasa; arriba lanza; el día siguiente (un parámetro `LocalDate`) vuelve a permitir.

**06 🟢 🎤 ¿Qué es un agregado y dónde viven sus invariantes?** Una respuesta.
- Firma: una versión anémica (`data class AccountData(var balance, var status)` y un `AccountService` que valida) y la
  del agregado de la lección
- Casos: con la anémica, cualquiera pone un saldo negativo sin pasar por el servicio; con el agregado no se puede.
  Responde: un agregado es un grupo de objetos que cambia junto bajo una raíz que protege sus reglas; se guarda y se
  carga entero; las invariantes viven en sus métodos.

**07 🟢 `pullEvents`.** Leer y vaciar.
- Firma: una prueba que hace tres operaciones y llama dos veces a `pullEvents`
- Casos: la primera devuelve tres eventos en orden; la segunda, ninguno. Comenta por qué el agregado guarda sus eventos
  en vez de publicarlos él mismo.

**08 🟢 Puerto de salida del motor.** Otro adaptador.
- Firma: `class CountingTradeSink : TradeSink` que cuenta ejecuciones por ticker
- Casos: tres órdenes que cruzan en dos tickers; el motor no cambió una línea.

**09 🟢 `internal` no es de paquete.** Medirlo.
- Firma: una función `internal` en `domain` llamada desde `adapters` y desde una prueba
- Casos: compila en los dos casos. Comenta qué haría falta para que `adapters` no pudiera verla (otro módulo de Gradle:
  el ⚡).

**10 🟢 Errores del dominio.** Excepciones con nombre.
- Firma: reemplaza los `check` de `Account` por excepciones de dominio selladas (`AccountError.Frozen`,
  `.InsufficientFunds`) en una copia
- Casos: la prueba distingue cada caso por tipo, no por mensaje. (En `fp` está la versión con `Either`).

**11 🟢 El adaptador en memoria como *fake*.** Rápido y fiel.
- Firma: una prueba de `TransferUseCase` con 1 000 transferencias contra el adaptador en memoria
- Casos: corre en milisegundos; la suma de saldos se conserva. Comenta por qué el contrato (`AccountRepositoryContract`)
  hace confiable al *fake*.

**12 🟢 🎤 ¿Qué problema resuelve el patrón outbox?** Una respuesta.
- Firma: una prueba que publica el evento directo desde el caso de uso (sin outbox) con un publicador que falla después
  de guardar
- Casos: los saldos cambiaron pero el evento se perdió. Responde: guardar el cambio y el evento en la misma transacción
  (la tabla outbox) y publicar después; así nunca se pierde, aunque puede repetirse (de ahí el consumidor idempotente).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 El outbox en JDBC.** Una tabla.
- Firma: `class JdbcOutbox(conn: Connection) : Outbox` con una tabla `outbox (event_id, type, payload, delivered)` y el
  evento serializado como texto simple
- Casos: pasa las mismas pruebas que `InMemoryOutbox` (escribe un contrato para el puerto); `pending` devuelve en orden de
  inserción.

**14 🟡 Unidad de trabajo.** Guardar y encolar juntos.
- Firma: `TransferUseCase` sobre `JdbcAccountRepository` y tu `JdbcOutbox` en la misma conexión y transacción
- Casos: si `outbox.append` falla, los saldos no cambian (rollback); si todo va bien, los dos quedan.

**15 🟡 Mapeo agregado ↔ fila.** Sin anotaciones en el dominio.
- Firma: un adaptador con JPA o Exposed (cópialos de `04-data` sin depender de esa sección; o simúlalo con un
  `AccountRow` y funciones `toRow`/`toDomain`)
- Casos: ida y vuelta conservan todo; el dominio sigue sin imports de persistencia (`violations` vacía).

**16 🟡 Bloqueo optimista en el caso de uso.** Reintentar.
- Firma: un `RetryingTransfer(useCase, attempts)` que reintenta ante `ConcurrentModification` recargando los agregados
- Casos: dos transferencias concurrentes desde dos hilos sobre la misma cuenta con el adaptador JDBC; las dos terminan
  y el saldo es correcto; cuenta los reintentos.

**17 🟡 Un puerto de entrada.** El caso de uso como interfaz.
- Firma: `interface TransferMoney { fun transfer(command: TransferCommand): TransferResult }` implementada por el caso
  de uso, y un adaptador de entrada (una función que recibe texto como llegaría de HTTP)
- Casos: el adaptador traduce entradas inválidas a errores sin llegar al dominio.

**18 🟡 Consumidor idempotente con almacenamiento.** Sobrevivir a un reinicio.
- Firma: un `IdempotentConsumer` que guarda los `eventId` vistos en una tabla (H2)
- Casos: reprocesar los mismos eventos con una instancia nueva del consumidor no los aplica de nuevo.

**19 🟡 🎤 Eventos en vez de dos agregados en una transacción.** La trampa del temario.
- Firma: un `TransferSaga` que debita el origen y deja un `Debited` en el outbox; un consumidor acredita el destino al
  recibirlo
- Casos: con el consumidor idempotente, un reintento no acredita dos veces; si el destino está congelado, el consumidor
  emite una compensación (crédito de vuelta al origen). Responde en un comentario por qué modificar dos agregados en una
  transacción esconde una regla de negocio.

**20 🟡 El motor del Mercado con persistencia.** Un adaptador JDBC.
- Firma: `class JdbcTradeSink(conn) : TradeSink` que guarda ejecuciones en H2
- Casos: el mismo flujo de órdenes con el sink en memoria y el JDBC deja las mismas ejecuciones.

**21 🟡 Órdenes como agregado.** `OrderBook` por ticker.
- Firma: un agregado `Book(symbol)` que envuelve `MatchingEngine` y emite eventos `OrderPlaced`, `TradeExecuted`
- Casos: los eventos salen en orden; un ticker distinto en la orden se rechaza.

**22 🟡 Lectura separada.** Un modelo de consulta.
- Firma: una proyección `AccountSummary(id, balance, movements)` que se arma consumiendo eventos (no leyendo el agregado)
- Casos: después de cinco operaciones, la proyección coincide con el agregado; se puede reconstruir desde cero.

**23 🟡 Validar en el borde, no en el dominio.** Qué va dónde.
- Firma: un adaptador de entrada que valida formato (el texto del id, el número) y un dominio que valida reglas (fondos)
- Casos: un id mal escrito no llega a crear un `AccountId` (pero si llega, el `init` lo frena igual: los dos niveles).

**24 🟡 Puertos con corrutinas.** `suspend` en el dominio.
- Firma: una copia de `AccountRepository` con funciones `suspend` y un adaptador en memoria
- Casos: el caso de uso con `runTest`; comenta si `suspend` en un puerto de dominio "filtra" infraestructura (no:
  `suspend` es del lenguaje).

**25 🟡 La regla con clases compiladas.** Más fiable que el texto.
- Firma: una versión de `violations` que lee las clases compiladas del dominio con `javap` (`06 · bytecode`) o con
  `Class.forName` + reflexión y busca referencias a paquetes prohibidos
- Casos: detecta un uso con nombre completo (`java.sql.Connection` sin `import`) que la regla por texto no ve.

**26 🟡 Un reloj como puerto.** El tiempo inyectado.
- Firma: `fun interface Clock { fun today(): LocalDate }` usado por el límite diario del 05
- Casos: la prueba controla el día; sin el puerto, la prueba depende de la fecha real.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Capas de Spring frente a hexagonal.** El mismo caso.
- Firma: la transferencia escrita "en capas" (un `AccountService` que usa un `AccountEntity` con todo público y un DAO) y
  la de la lección
- Casos: mismas pruebas de comportamiento. Responde en un comentario qué cambia al agregar una regla nueva, al cambiar de
  base y al probar, y cuándo la arquitectura en capas basta.

**28 🟠 El contrato del outbox.** Al menos una vez.
- Firma: un contrato abstracto para `Outbox` (como `AccountRepositoryContract`) con pruebas de orden, entrega y
  re-entrega tras un fallo, corrido contra el adaptador en memoria y el JDBC del 13
- Casos: los dos adaptadores pasan las mismas pruebas.

**29 🟠 Relevo concurrente.** Dos relevos a la vez.
- Firma: dos `OutboxRelay` corriendo en dos hilos sobre el outbox JDBC, con `SELECT … FOR UPDATE SKIP LOCKED` (en H2,
  verifica si lo soporta; si no, un bloqueo por fila con `FOR UPDATE`)
- Casos: cada evento se entrega una vez (sin el consumidor idempotente, cuéntalo); sin el bloqueo, algunos se duplican.

**30 🟠 Agregado con versión y eventos.** *Event sourcing* del ledger.
- Firma: un `Account` que se reconstruye desde sus eventos (`fold`) en vez de guardar el saldo, con un repositorio que
  guarda eventos
- Casos: el saldo reconstruido coincide con el del agregado de la lección; la versión es el número de eventos.

**31 🟠 Antecorrupción.** Un sistema externo con otro modelo.
- Firma: una "API de pagos" externa (simulada) con montos en `Double` y estados en códigos numéricos, y una capa
  anticorrupción que la traduce a tipos del dominio
- Casos: los códigos desconocidos se rechazan en la capa, no llegan al dominio; los montos se redondean con regla.

**32 🟠 Contextos delimitados.** Banco y Mercado separados.
- Firma: dos paquetes de dominio (`bank` y `market`) que no se importan entre sí, y un "puente de liquidación" en la capa
  de aplicación que traduce un `Trade` en un débito y un crédito (como en `docs/Casos.md`)
- Casos: la regla de dependencias aplicada a cada dominio contra el otro; una compra sin saldo se rechaza antes de entrar
  al libro.

**33 🟠 🎤 Outbox frente a CDC.** Una respuesta.
- Firma: un comentario y una prueba que simula *Change Data Capture* leyendo los cambios de una tabla `account_log`
  (escrita por el adaptador) en vez de un outbox
- Casos: los dos producen los mismos eventos. Responde: el outbox escribe eventos explícitos de dominio; CDC deriva
  cambios de filas (no sabe el "por qué"); los dos necesitan consumidores idempotentes.

**34 🟠 Pruebas de arquitectura más ricas.** Reglas por capa.
- Firma: extiende `violations` a una tabla de reglas: `domain` no ve `application` ni `adapters`; `application` no ve
  `adapters`; `adapters` ve todo
- Casos: los paquetes de la lección cumplen; un import de `adapters` en `application` (texto de prueba) se marca.

**35 🟠 Idempotencia de comandos.** La misma transferencia dos veces.
- Firma: un `TransferCommand` con `requestId` y un registro de comandos procesados en el caso de uso
- Casos: el mismo `requestId` dos veces mueve una sola vez y devuelve el mismo resultado; con el adaptador JDBC, el
  registro es una tabla con clave única.

**36 🟠 El motor como núcleo puro.** Propiedades.
- Firma: 10 000 órdenes al azar (semilla fija) contra `MatchingEngine` y un modelo de referencia ingenuo (ordenar y
  cruzar con listas)
- Casos: mismas ejecuciones en los dos; ninguna ejecución con compra por debajo de la venta; cantidad ejecutada ≤
  cantidad pedida.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Módulos de Gradle de verdad.** Un adelanto del ⚡.
- Firma: un proyecto Gradle aparte en `practice/` (o en un directorio de prueba) con `domain` y `adapters`, donde
  `domain` no tiene H2 ni JDBC en su classpath
- Casos: un import de `java.sql` en `domain` compila (está en el JDK) pero tu regla lo marca; un import de H2 no compila.
  Comenta qué garantiza el classpath y qué necesita una prueba.

**38 🔴 Sagas con compensación.** Una transferencia entre monedas.
- Firma: una saga de tres pasos (debitar, convertir con un servicio externo, acreditar) con compensación de cada paso si
  el siguiente falla, conducida por eventos del outbox
- Casos: falla en la conversión → el débito se compensa; falla en el crédito → se compensa la conversión y el débito;
  todo idempotente ante reintentos.

**39 🔴 Hexagonal con corrutinas y Flow.** Puertos reactivos.
- Firma: un puerto `fun events(): Flow<AccountEvent>` y un adaptador que publica en un `SharedFlow` desde el relevo
- Casos: dos suscriptores (proyección y notificaciones) reciben todo; cancelar uno no afecta al otro.

**40 🔴 Un framework de pruebas de arquitectura mínimo.** Tu ArchUnit.
- Firma: un DSL `architecture { layer("domain") mayOnlyDependOn(nothing); layer("application") mayOnlyDependOn("domain")
  }` que evalúa las reglas sobre los fuentes
- Casos: las reglas de la lección; un mensaje de falla que dice archivo, línea e import. Compara con ArchUnit y Konsist.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Núcleo hexagonal con ledger DDD.** Módulos de Gradle `domain` (sin dependencias), `adapters` y `app`, con el
motor de emparejamiento y el ledger.
- Firma: un build multimódulo (en un directorio propio fuera de `07-design/src`, o en `practice/` como proyecto Gradle
  aparte) donde `domain` tiene el agregado `Account`, sus eventos, el `MatchingEngine` y los puertos; `adapters` tiene
  los adaptadores en memoria y JDBC (H2) y el outbox; `app` arma todo y corre un recorrido; lo `internal` del dominio ya
  no es visible desde `adapters`
- **Se verifica con:** una prueba que falla si `domain` importa algo de Spring, JPA o JDBC (como `ArchitectureTest`, y el
  classpath de `domain` sin esas librerías); el mismo contrato de puertos pasando con el adaptador en memoria y con el
  JDBC; y una prueba de que el outbox entrega cada evento una sola vez a un consumidor falso aunque se reintente.

[↑ Volver al índice](#índice)
