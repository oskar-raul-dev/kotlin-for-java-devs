# Ejercicios: Arrow — `Either`, `Raise`, optics (fp)

<!-- toc -->
## Índice

- [Ejercicios: Arrow — `Either`, `Raise`, optics (fp)](#ejercicios-arrow--either-raise-optics-fp)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `fp` · **Dónde se resuelven:** `fp/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../fp/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 07-design test --tests '*.fp.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`FieldError`, `BankError`, `httpStatus`, `AccountId`, `RawTransferRequest`, `TransferRequest`,
> `accountId`, `currency`, `positiveAmount`, `validateFirst`, `validateAll`, `FunctionalTransferService`, `FxClient`,
> `Account`, `TransferReceipt`, `unsafeParse`, `Limits`, `Owner`, `AccountProfile`, `raiseDailyLimit`, `ownerEmail`) y
> el caso de la sección (`cases`: `Money`). Arrow 2.3.0: `Validated` y `Either.zip` de la 1.x ya no existen; los
> ejemplos viejos de internet no compilan. Para usar `@optics` en clases tuyas de `practice/`, agrégales `companion
> object` (KSP genera las lentes al compilar). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Excepciones, `Result` o `Either`: ¿cuándo cada uno?** Tres versiones.
- Firma: `parseAmount(raw: String)` en tres versiones: lanza `IllegalArgumentException`, devuelve `Result<BigDecimal>`
  (`runCatching`) y devuelve `Either<FieldError, BigDecimal>`
- Casos: válido e inválido en las tres. Responde en un comentario: excepciones para lo excepcional (un bug, la red
  caída); `Result` cuando el error es "cualquier `Throwable`" (y cuidado: `runCatching` atrapa también
  `CancellationException`); `Either` cuando el error es parte del dominio y tiene un tipo.

**02 🟢 `Either.Right` y `Left`.** Construir y leer.
- Firma: `fun signOf(amount: BigDecimal): Either<String, Int>`
- Casos: positivo → `Right(1)`; cero → `Left("cero")`; usa `fold`, `getOrNull`, `leftOrNull` e `isRight` en la prueba.

**03 🟢 `map` y `mapLeft`.** Transformar cada lado.
- Firma: `fun amountInCents(raw: String): Either<String, Long>` usando `either { positiveAmount(raw) }`
  (con `withError` o `mapLeft` para convertir `FieldError` en texto)
- Casos: `"12.50"` → `Right(1250)`; `"-1"` → `Left` con el texto del error.

**04 🟢 `ensure` y `ensureNotNull`.** Cortar con un error.
- Firma: `fun findOpen(accounts: Map<AccountId, Account>, id: AccountId): Either<BankError, Account>`
- Casos: inexistente → `AccountNotFound`; congelada → `AccountFrozen`; abierta → la cuenta.

**05 🟢 `bind()` encadena.** Sin `flatMap` anidados.
- Firma: `fun parseRequest(raw: RawTransferRequest): Either<FieldError, TransferRequest>` escrito con `flatMap`
  anidados y luego con `either { … .bind() }`
- Casos: mismos resultados; comenta cuál se lee mejor con cuatro pasos.

**06 🟢 🎤 ¿Qué hace `Raise` y por qué no es "solo `flatMap`"?** Una respuesta.
- Firma: una función `fun Raise<FieldError>.parsePair(a: String, b: String): Pair<BigDecimal, BigDecimal>` que llama a
  `positiveAmount` dos veces sin ningún `bind`
- Casos: la usas desde `either { }`, desde `nullable { }` (con otro tipo de error) y con `recover`. Responde en un
  comentario: `Raise<E>` es un contexto que puede cortar con un `E`; las funciones con ese receptor se escriben en estilo
  directo y se componen sin envolver ni desenvolver; por debajo usa excepciones sin traza, no cadenas de
  `flatMap`.

**07 🟢 `nullable { }`.** Raise con nulos.
- Firma: `fun ownerDomain(profile: AccountProfile?): String?` con `nullable { val p = profile.bind(); … }`
- Casos: perfil nulo → `null`; correo sin `@` → `null` (usa `ensure`); correo válido → el dominio.

**08 🟢 La frontera con excepciones.** `Either.catch`.
- Firma: `fun rateOrError(client: FxClient, from: Currency, to: Currency): Either<BankError.FxUnavailable, BigDecimal>`
- Casos: el cliente responde → `Right`; lanza `IOException` → `Left` con el mensaje. Comenta por qué el `catch` va en la
  frontera y no en todo el código.

**09 🟢 `getOrElse` y `fold`.** Salir del `Either`.
- Firma: `fun balanceText(service: FunctionalTransferService, raw: RawTransferRequest): String` que devuelve
  `"OK <entry>"` o `"ERROR <status>"`
- Casos: un caso de cada lado; `fold` obliga a tratar los dos.

**10 🟢 `NonEmptyList`.** Una lista que no puede estar vacía.
- Firma: `fun firstError(errors: NonEmptyList<FieldError>): FieldError` sin `?` ni `!!`
- Casos: `head` siempre existe; `nonEmptyListOf()` sin argumentos no compila (anota el error); `toNonEmptyListOrNull()`
  de una lista vacía da `null`.

**11 🟢 La trampa: excepciones dentro de `either`.** Medirla.
- Firma: `unsafeParse` de la lección y una versión segura con `catch({ BigDecimal(raw) }) { raise(InvalidAmount(raw)) }`
- Casos: la insegura lanza `NumberFormatException`; la segura devuelve `Left`. Comenta qué pasa si atrapas `Throwable`
  dentro de un `either` (atraparías el corte de `raise` en versiones viejas; hoy Arrow lo protege: compruébalo).

**12 🟢 Optics: leer y escribir.** `get`, `set`, `modify`.
- Firma: con `AccountProfile.limits.monthly` y `AccountProfile.owner.name`
- Casos: `get` da el valor; `set` devuelve otra instancia con el cambio; `modify` aplica una función; el original no
  cambia.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo acumulas errores de validación?** Un formulario nuevo.
- Firma: `RawAccountRequest(id, owner, email, dailyLimit, currency)` y `fun validateAccount(raw):
  Either<NonEmptyList<FieldError>, …>` con `zipOrAccumulate` de cinco campos (agrega los `FieldError` que hagan falta)
- Casos: todo válido; tres campos inválidos → tres errores. Responde en un comentario la diferencia entre `either { }`
  (cortocircuito) y `zipOrAccumulate` (acumula) y por qué un formulario quiere lo segundo.

**14 🟡 `mapOrAccumulate`.** Validar una lista.
- Firma: `fun validateBatch(raws: List<RawTransferRequest>): Either<NonEmptyList<FieldError>, List<TransferRequest>>`
- Casos: tres válidas → tres; dos inválidas en posiciones distintas → todos sus errores juntos. Decide si los errores
  dicen en qué posición estaban (ponlo en el tipo).

**15 🟡 Errores con contexto.** De `FieldError` a errores por campo.
- Firma: `data class FieldProblem(val field: String, val error: FieldError)` y una versión de `validateAll` que dice qué
  campo falló (con `withError`)
- Casos: `"from"` y `"amount"` inválidos → dos problemas con su campo.

**16 🟡 `recover` y alternativas.** Intentar otra cosa.
- Firma: `fun rateWithFallback(primary: FxClient, backup: FxClient, …): Either<BankError, BigDecimal>` con `recover`
- Casos: el primario responde; el primario falla y el respaldo responde; los dos fallan → error del respaldo (o un
  error que junte los dos: decide).

**17 🟡 Componer servicios con `Raise`.** Sin `bind` en cada línea.
- Firma: separa `FunctionalTransferService.transfer` en funciones `Raise<BankError>.loadAccounts(…)`,
  `.checkFunds(…)` y `.convert(…)`
- Casos: el servicio da los mismos resultados que el de la lección (reusa sus casos de `FpTest`).

**18 🟡 `either` y corrutinas.** `suspend` dentro de `Raise`.
- Firma: `suspend fun transferAsync(…): Either<BankError, TransferReceipt>` con un cliente de tasas `suspend`
  (`delay` para simular red)
- Casos: con `runTest`, el error de la red se convierte en `FxUnavailable`; dos transferencias en paralelo con `async`
  y `awaitAll` (o `parZip` de arrow-fx si lo agregas pidiendo la versión).

**19 🟡 Errores de dominio sellados y HTTP.** Una tabla completa.
- Firma: amplía `BankError` con `DailyLimitExceeded(limit, attempted)` y `DuplicateRequest(key)` en una copia
- Casos: `httpStatus` deja de compilar hasta cubrir los nuevos (anota el error); asigna 422 y 409 y pruébalos.

**20 🟡 🎤 ¿Dónde no poner `Either`?** La infraestructura.
- Firma: un repositorio con `Either<DbError, Account>` en cada método y un controlador que lo usa, y la versión donde
  el repositorio lanza y solo el servicio de dominio devuelve `Either`
- Casos: compara líneas y `bind`/`fold` necesarios en cada capa. Responde en un comentario qué errores son de dominio
  (fondos insuficientes) y cuáles de infraestructura (base caída), y por qué mezclarlos complica.

**21 🟡 Optics con colecciones.** `Every` y `index`.
- Firma: una cartera `@optics data class Portfolio(val positions: List<Position>)` y una función que sube 5 % el precio de
  todas las posiciones de un ticker con `Every.list()` (o `Traversal`)
- Casos: solo cambian las del ticker; el resto queda igual.

**22 🟡 Optics con `sealed`.** `Prism`.
- Firma: `@optics sealed interface Instrument { data class Stock(…), data class Bond(…) }` y un `Prism` que modifica solo
  los bonos
- Casos: una lista mixta; los acciones no cambian. Comenta qué genera KSP para una jerarquía sellada.

**23 🟡 `copy` anidado frente a optics.** Cuándo vale la pena.
- Firma: un cambio a tres niveles de profundidad (perfil → titular → dirección → ciudad) con `copy` y con optics
- Casos: mismo resultado; cuenta líneas y paréntesis. Comenta el costo de KSP en el build (mide el tiempo de
  `compileKotlin` con y sin `@optics`).

**24 🟡 `Option` frente a `T?`.** Lo que recomienda Arrow.
- Firma: la misma búsqueda con `Option<Account>` y con `Account?`
- Casos: un caso donde `T?` no alcanza: un mapa de `String` a `Account?` donde "no está" y "está con valor nulo" son
  distintos (anidar `Option<Account?>`). Comenta por qué Arrow recomienda los nulables de Kotlin salvo en ese caso.

**25 🟡 Idempotencia funcional.** Un mapa de resultados.
- Firma: `fun transferOnce(key: String, raw: RawTransferRequest): Either<BankError, TransferReceipt>` que devuelve el
  mismo `Either` (también si fue `Left`) para la misma clave
- Casos: la misma clave dos veces → un solo movimiento de saldo y resultados iguales; una clave repetida con otra
  solicitud → `DuplicateRequest` (del 19).

**26 🟡 Validación con reglas como datos.** Una lista de chequeos.
- Firma: `typealias Rule = Raise<FieldError>.(RawTransferRequest) -> Unit` y `fun validateWith(rules: List<Rule>, raw)`
  que acumula los errores de todas las reglas con `mapOrAccumulate`
- Casos: agregar una regla es una línea; tres reglas violadas → tres errores.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 `Either` frente a excepciones selladas.** El mismo servicio.
- Firma: el `TransferService` de `01 · exceptions` (con `BankException` sellada) y el de esta lección, con la misma tabla
  de casos
- Casos: los dos dan los mismos códigos HTTP. Responde en un comentario qué gana cada uno (firma explícita, composición,
  rendimiento, interoperabilidad con Java y con Spring, depuración).

**28 🟠 Pruebas de propiedades a mano.** Todos los errores, siempre.
- Firma: un generador con semilla de `RawTransferRequest` (campos válidos e inválidos al azar) y una prueba que corre
  1 000 casos y verifica que `validateAll` devuelve exactamente un error por campo inválido
- Casos: con semilla fija; si falla, imprime el caso mínimo (achícalo a mano quitando campos inválidos). En `05 ·
  kotest` está la versión con `checkAll`.

**29 🟠 Un `Raise` propio.** Contexto de errores tipado.
- Firma: `class Validator<E> { val errors = mutableListOf<E>() }` y un DSL `validate { check(cond) { error } }` que
  acumula sin Arrow
- Casos: igual a `validateAll` en tres solicitudes; compara líneas con la versión de Arrow.

**30 🟠 *Railway* con efectos.** Auditoría solo si salió bien.
- Firma: `fun transferAudited(…, audit: MutableList<String>): Either<BankError, TransferReceipt>` que registra con
  `onRight`/`onLeft` (o `tap`) sin romper la cadena
- Casos: éxito → una línea `OK`; error → una línea `ERROR <tipo>`; el resultado no cambia.

**31 🟠 Transacciones y `Either`.** Deshacer ante `Left`.
- Firma: un `InMemoryLedger` con `fun <T> inTransaction(block: Raise<BankError>.() -> T): Either<BankError, T>` que
  descarta los cambios si el bloque corta con `raise`
- Casos: dos movimientos y luego `raise`: ninguno queda; dos movimientos sin error: los dos quedan.

**32 🟠 Optics generadas frente a escritas a mano.** `Lens(get, set)`.
- Firma: la lente `AccountProfile.limits.daily` escrita a mano con `Lens(get = …, set = …)` y compuesta con `+`
- Casos: se comporta igual que la generada (las leyes de las lentes: `set(get(s))` no cambia `s`; `get(set(s, a)) ==
  a`; prueba las dos leyes en las dos).

**33 🟠 🎤 Errores funcionales en Spring.** El controlador.
- Firma: un controlador de `09 · boot` (cópialo aquí sin Spring: una función `handle(body): Pair<Int, String>`) que usa
  `FunctionalTransferService` y traduce con `httpStatus`
- Casos: los cinco códigos. Responde en un comentario cómo lo harías con `@ControllerAdvice` (excepciones) y con
  `Either` (mapeo explícito), y cuál prefieres.

**34 🟠 Agregar errores de fuentes distintas.** `zipOrAccumulate` heterogéneo.
- Firma: validar una solicitud que necesita la cuenta (consulta), la tasa (cliente) y el formulario, acumulando los
  errores de las tres fuentes en un solo tipo
- Casos: si fallan las tres, aparecen los tres errores; si falla una, solo esa.

**35 🟠 Reintentos tipados.** `Schedule` o a mano.
- Firma: `fun <E, A> retryOn(times: Int, retryable: (E) -> Boolean, block: () -> Either<E, A>): Either<E, A>`
- Casos: un `FxUnavailable` se reintenta hasta tres veces; un `InsufficientFunds` no se reintenta nunca (cuenta llamadas).

**36 🟠 Lentes para un agregado.** Modificar la cuenta del Banco.
- Firma: un `Account` con `owner`, `limits` y `flags` anotado con `@optics`, y operaciones `raiseLimit`, `changeEmail`,
  `freeze` como funciones de lentes reutilizables
- Casos: componer dos operaciones en una sola función; aplicarlas a 1 000 cuentas con `map`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un intérprete de reglas de negocio.** Reglas como datos, errores como valores.
- Firma: reglas de transferencia (`maxAmount`, `sameCurrencyOnly`, `businessHours`) como un `sealed` y un intérprete
  `Raise<NonEmptyList<BankError>>.check(rules, request)` que acumula
- Casos: cada regla sola y combinadas; agregar una regla no toca el intérprete más que en un `when`.

**38 🔴 Validación aplicativa propia.** Entender `zipOrAccumulate`.
- Firma: implementa `fun <E, A, B, C> zipAcc(a: Either<NonEmptyList<E>, A>, b: …, f: (A, B) -> C)` sin Arrow (solo
  `sealed` y `when`) y úsalo para validar dos campos
- Casos: igual a Arrow con los cuatro casos (bien-bien, mal-bien, bien-mal, mal-mal: acumula).

**39 🔴 El servicio completo, con propiedades.** Invariantes.
- Firma: 1 000 transferencias al azar (semilla fija) contra `FunctionalTransferService` con cinco cuentas
- Casos: la suma de saldos en USD (convirtiendo con la tasa fija del cliente falso) solo cambia por redondeo; ningún
  saldo negativo; cada `Left` dejó los saldos como estaban (compáralos antes y después).

**40 🔴 Arrow sin Arrow.** Lo mínimo de `Raise`.
- Firma: `class MyRaise<E> { fun raise(e: E): Nothing }` con una excepción sin traza (`fillInStackTrace` vacío) y
  `fun <E, A> myEither(block: MyRaise<E>.() -> A): Either<E, A>`
- Casos: `ensure` y `bind` propios; mide el costo de una excepción con y sin traza (100 000 cortes). Explica por qué Arrow
  usa ese truco y qué pasa con las corrutinas.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ `TransferService` funcional.** El ⚡ de `01 · exceptions` (`CompleteTransferService`) reescrito con `Either` y
`Raise`.
- Firma: `class CompleteFunctionalTransferService(...)` con `fun transfer(request: RawTransferRequest, idempotencyKey:
  String): Either<BankError, TransferReceipt>` y `fun respond(…): Pair<Int, String>`: validación que acumula todos los
  errores (400), cuenta congelada (423), fondos insuficientes (422), conversión por `FxClient` con su falla convertida en
  la frontera (503), idempotencia por clave (la misma clave devuelve el mismo resultado, también si fue `Left`) y los
  dos movimientos de cada transferencia
- **Se verifica con:** la misma tabla de casos del ⚡ de `exceptions` (solicitud → resultado → código HTTP) pasando con
  la versión funcional (copia la tabla: las secciones no dependen entre sí), y una prueba basada en propiedades
  (generador con semilla, como el 28) de que la validación devuelve **todos** los errores de una solicitud inválida.

[↑ Volver al índice](#índice)
