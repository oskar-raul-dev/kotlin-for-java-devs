# 🐉 2 · Producto full-stack de finanzas

<!-- toc -->
## Índice

- [🐉 2 · Producto full-stack de finanzas](#-2--producto-full-stack-de-finanzas)
  - [Qué es](#qué-es)
  - [Lo que ya está](#lo-que-ya-está)
  - [Reglas](#reglas)
  - [Se verifica con](#se-verifica-con)
  - [Pistas](#pistas)
<!-- /toc -->

> **Cruza:** `04-data` (el ledger), `09-spring`/`10-ktor` (el backend), `11-multiplatform`/`12-android` (el cliente) y
> `08-build` (CI y empaquetado nativo) · **Caso:** los dos, unidos por el
> [puente de liquidación](../../docs/Casos.md#el-puente-liquidación) · **Correr:**
> `./gradlew -p 27-dragons/02-fullstack test` (falla hasta que esté resuelto; la de punta a punta pide Docker).

[↑ Volver al índice](#índice)

## Qué es

Un backend que recibe órdenes del Mercado, las empareja y liquida cada ejecución como un asiento del ledger del Banco,
y un cliente KMP (Android, escritorio y web) que opera, ve su saldo y su portafolio, funciona sin red y sincroniza. Con
CI y binario nativo del backend.

[↑ Volver al índice](#índice)

## Lo que ya está

| Módulo | Qué trae | Lo tuyo |
|---|---|---|
| `domain` | El modelo compartido (`OrderRequest`, `OrderResult`, `Execution`, `JournalEntry`, `Position`, `PriceUpdate`) y las interfaces `LedgerStore` y `Exchange` | `inMemoryLedgerStore`, `jdbcLedgerStore`, `settlingExchange` |
| `backend` | La firma de `fullstackModule` con las rutas documentadas | Las rutas (Ktor, como `10-ktor`) |
| `client` | `ExchangeApi`, `Outbox` y `OfflineFirstClient` | El cliente HTTP, la cola y la sincronización |
| `verification` | Las pruebas del criterio | Nada: tienen que pasar sin tocarlas |
| `ci` | Dónde va el pipeline | `ci/workflow.yml` |

El cliente va en la JVM para que las pruebas lo usen; en tu solución, ese mismo código vive en `commonMain` del cliente
KMP (con SQLDelight como cola local, como la capa de `04 · sqldelight` y `11 · shared`) y la app muestra los precios en
vivo por el WebSocket.

[↑ Volver al índice](#índice)

## Reglas

1. El chequeo que cruza los casos: una compra se valida contra el saldo (cantidad × precio límite) **antes** de entrar
   al libro; una venta, contra la posición.
2. Cada ejecución es **un** asiento balanceado (débitos = créditos) con su `journalEntryId`; el efectivo y las acciones
   se conservan siempre.
3. `clientOrderId` hace idempotente una orden: repetirla devuelve el mismo resultado sin volver a ejecutarla.
4. Montos en centavos (`Long`): exactos en todas las plataformas.
5. Las firmas públicas de los cuatro módulos no cambian (las pruebas dependen de ellas).

[↑ Volver al índice](#índice)

## Se verifica con

- **De punta a punta** (`EndToEndTest`): backend Ktor sobre PostgreSQL en Testcontainers y el cliente por HTTP; una compra
  sin saldo se rechaza antes de entrar al libro y una con saldo termina en un asiento balanceado y una posición.
- **Liquidación** (`SettlementTest`): las mismas reglas en memoria, la idempotencia y una prueba de carga (500 órdenes en
  10 corrutinas) donde la suma de saldos y de acciones se conserva y ningún asiento queda desbalanceado.
- **Sin red** (`OfflineSyncTest`): una orden hecha sin conexión queda en la cola y llega al servidor exactamente una vez,
  con reintentos de por medio.
- **CI** (`ContinuousIntegrationTest`): `ci/workflow.yml` construye el binario nativo del backend (`nativeCompile`, como
  `08 · packaging`) y corre todas las pruebas.

[↑ Volver al índice](#índice)

## Pistas

- Empieza por `inMemoryLedgerStore` y `settlingExchange` con un `Mutex` (`02 · sync`): las cuatro pruebas de
  `SettlementTest` no necesitan red ni base.
- El libro: dos colas ordenadas por precio y llegada; reutiliza lo que escribiste en el ⚡ de `05 · kotest`.
- `jdbcLedgerStore`: el esquema del ledger de `jdbc` (actualizaciones relativas, transacción por ejecución).
- La cola sin red: guarda la orden antes de mandarla y bórrala solo cuando el servidor contesta; el servidor deduplica
  por `clientOrderId`.

[↑ Volver al índice](#índice)
