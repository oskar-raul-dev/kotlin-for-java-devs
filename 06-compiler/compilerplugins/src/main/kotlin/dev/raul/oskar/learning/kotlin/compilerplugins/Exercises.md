# Ejercicios: all-open, no-arg, serialization, power-assert, uno propio con FIR

<!-- toc -->
## Índice

- [Ejercicios: all-open, no-arg, serialization, power-assert, uno propio con FIR](#ejercicios-all-open-no-arg-serialization-power-assert-uno-propio-con-fir)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `compilerplugins` · **Dónde se resuelven:** lo de los plugins oficiales en `compilerplugins/practice/ExNN<Nombre>.kt`
> (en `06-compiler/compilerplugins/src/main/kotlin/...`) con su prueba en `compilerplugins/src/test/kotlin/.../compilerplugins/practice/`;
> lo del plugin propio en `compilerplugins/fir-plugin/src/main/kotlin/.../compilerplugins/fir/practice/` con pruebas de
> compilación en memoria en `compilerplugins/fir-plugin/src/test/kotlin/.../compilerplugins/fir/practice/` (como
> `LedgerPluginTest`) · **Correr:** `./gradlew -p 06-compiler :compilerplugins:test --tests '*.practice.*'` y
> `./gradlew -p 06-compiler :compilerplugins:fir-plugin:test --tests '*.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Los plugins oficiales se configuran en `compilerplugins/build.gradle.kts` (`allOpen`, `noArg`, `powerAssert`); un
> cambio ahí afecta a todo el módulo, así que las anotaciones nuevas van con nombre propio. El plugin FIR se compila
> contra kotlin-compiler-embeddable **2.4.21** exacto (API interna: si algo de este enunciado no existe en esa versión,
> gana lo que diga el compilador y se anota). Parte de `LedgerPluginRegistrar`, `LedgerFirRegistrar`, `LedgerCheckers`,
> `DataClassEntityChecker` y `LedgerDiagnostics`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 09, 17, 25, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué existen `kotlin-spring` y `kotlin-jpa`?** Una respuesta con pruebas.
- Firma: una prueba que comprueba con `Modifier.isFinal` una clase con `@Proxied` y otra sin, y que construye
  `AccountEntity` por su constructor sin argumentos
- Casos: abierta y cerrada; el constructor existe. Responde en un comentario: Kotlin cierra todo por defecto y los
  proxies por subclase necesitan clases abiertas (all-open); JPA instancia por un constructor vacío (no-arg). Los dos
  "presets" son esos plugins con las anotaciones de Spring y de JPA ya cargadas.

**02 🟢 Otra anotación para all-open.** En el build.
- Firma: `annotation class Audited` agregada a `allOpen { annotation(…) }` y `@Audited class LedgerService`
- Casos: `LedgerService` no es final y sus métodos tampoco; una `private fun` sigue cerrada (mídelo).

**03 🟢 All-open con meta-anotación.** Como `@Service`.
- Firma: `@Proxied annotation class Facade` y `@Facade class FxFacade`
- Casos: `FxFacade` queda abierta sin estar listada en el build (all-open sigue meta-anotaciones). Explica por qué
  `@Service` de Spring funciona con kotlin-spring.

**04 🟢 `noArg` con `invokeInitializers`.** Lo que cambia.
- Firma: una anotación nueva `@NoArgInit` en un **subproyecto de práctica** o un comentario con la configuración, y la
  prueba del caso
- Casos: con `invokeInitializers = true`, `status` vale `"OPEN"` tras el constructor vacío; sin la opción, `null` (como
  la lección). Anota por qué no es el valor por defecto.

**05 🟢 🎤 ¿Qué hace kotlinx-serialization al compilar?** Mirarlo.
- Firma: una prueba que liste con reflexión de Java los métodos de `TransferRequest$$serializer` y de `TransferRequest.Companion`
- Casos: `serialize`, `deserialize`, `getDescriptor`, `childSerializers`; el `Companion` tiene `serializer()`. Responde
  en un comentario por qué no necesita kotlin-reflect y qué gana frente a Jackson.

**06 🟢 Nombres de campo.** `@SerialName`.
- Firma: `@Serializable data class FxQuote(@SerialName("currency_pair") val pair: String, val rateMicros: Long)`
- Casos: el JSON usa `currency_pair`; decodifica de vuelta.

**07 🟢 Campos desconocidos.** `ignoreUnknownKeys`.
- Firma: decodificar `{"from":"A","to":"B","amountCents":1,"channel":"web"}`
- Casos: con `ledgerJson` lanza (copia el mensaje); con `Json { ignoreUnknownKeys = true }`, decodifica.

**08 🟢 power-assert en una prueba propia.** `assertEquals`.
- Firma: una prueba que falle a propósito con `assertEquals(expectedCents, ledger.sum())` dentro de `assertFailsWith`
- Casos: el mensaje muestra el valor de `ledger.sum()` y de `expectedCents`. Compara con el mensaje sin power-assert
  (quita la función de la lista en un comentario y copia el antes y el después).

**09 🟢 🎤 ¿Qué es FIR?** Una respuesta con el plugin.
- Firma: una prueba que compile con el plugin de la lección un archivo con un error de tipos y una entidad `data class`
- Casos: aparecen el error de tipos y el aviso del plugin, los dos del frontend. Responde en un comentario: FIR (*Frontend
  IR*) es la representación del frontend K2, donde se resuelven nombres y tipos; los checkers corren sobre ella. Después
  viene el backend (IR → bytecode).

**10 🟢 El plugin sin registrar.** Nada pasa.
- Firma: compilar la misma entidad sin `compilerPluginRegistrars`
- Casos: sin aviso (como la prueba de la lección); anota qué hace falta para que Gradle lo active (`kotlinCompilerPluginClasspath`
  o un `KotlinCompilerPluginSupportPlugin`).

**11 🟢 `@Suppress` del diagnóstico propio.** A nivel de archivo.
- Firma: `@file:Suppress("JPA_ENTITY_AS_DATA_CLASS")` con dos entidades
- Casos: ningún aviso; el mismo archivo sin la anotación, dos.

**12 🟢 Las anotaciones de JPA reales.** Con `jakarta.persistence-api`.
- Firma: agrega `jakarta.persistence:jakarta.persistence-api:3.2.0` a las pruebas del plugin y compila con ella en vez de
  la copia mínima
- Casos: el aviso sale igual (el checker mira el `ClassId`, no de dónde viene la clase).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 La trampa de all-open en entidades.** Un `val` sobrescrito.
- Firma: `@Proxied class Account(val id: String) { val display: String = "ACC $id" }` y un "proxy" de prueba que
  sobrescribe `display`
- Casos: leer `display` por el tipo base devuelve lo del proxy. Explica por qué Hibernate sobrescribe getters en sus
  proxies perezosos y qué ve tu código.

**14 🟡 Una entidad no-arg con colecciones.** El `null` escondido.
- Firma: `@NoArg class JournalEntry(val id: Long) { val postings: MutableList<String> = mutableListOf() }`
- Casos: por el constructor vacío, `postings` es `null` y `postings.add(…)` lanza NPE; con `lateinit` o una inicialización
  perezosa propia, no. Explica cómo lo resuelven JPA y Hibernate al cargar.

**15 🟡 Serializador propio.** `BigDecimal` como texto.
- Firma: `object BigDecimalAsString : KSerializer<BigDecimal>` y `@Serializable(with = …)` en un monto
- Casos: `"12.50"` en el JSON (no un número); ida y vuelta sin perder escala.

**16 🟡 Jerarquías `sealed`.** Polimorfismo.
- Firma: `@Serializable sealed interface LedgerEvent` con `Opened` y `Transferred`
- Casos: el JSON lleva `"type"` con el nombre de la clase (o `@SerialName`); decodifica al subtipo correcto.

**17 🟡 🎤 Plugin del compilador frente a procesador KSP.** El mismo diagnóstico.
- Firma: un procesador KSP (en `ksp:processor`, de práctica) que avise de una entidad `data class`, y el plugin de la lección
- Casos: los dos avisan; compara en un comentario: KSP corre antes y no puede tocar el código, el plugin vive en el
  compilador (API inestable), y solo el plugin puede ser un **error** que el IDE subraye mientras escribes (con el plugin
  del IDE).

**18 🟡 Un error en vez de aviso.** `error0`.
- Firma: `LedgerDiagnostics.MONEY_FROM_DOUBLE` con `error0` y un checker de llamadas (`FirFunctionCallChecker`) que
  detecte `BigDecimal(<Double>)`
- Casos: `BigDecimal(0.1)` es error de compilación con línea y columna; `BigDecimal("0.1")` y `BigDecimal.valueOf(10, 2)`
  no. Es medio ⚡.

**19 🟡 Posición del diagnóstico.** Dónde se subraya.
- Firma: el mismo aviso con `SourceElementPositioningStrategies.DECLARATION_NAME` en vez de `DATA_MODIFIER`
- Casos: la columna cambia a la del nombre de la clase (mídela); anota cuál prefieres y por qué.

**20 🟡 Un diagnóstico con parámetro.** `warning1`.
- Firma: el aviso nombra la clase: "AccountEntity es una entidad…"
- Casos: el texto exacto con el nombre; usa un `DiagnosticParameterRenderer` (por ejemplo, `CommonRenderers.STRING`, si
  existe en 2.4.21; si no, documenta lo que usaste).

**21 🟡 power-assert con funciones propias.** La regla de la firma.
- Firma: `fun requireBalanced(condition: Boolean, message: () -> String = { "" })` agregada a `powerAssert { functions }`
- Casos: el mensaje lleva el diagrama; explica por qué power-assert necesita que el último parámetro sea un `String` o
  una lambda que devuelve `String`.

**22 🟡 Lombok desde Kotlin.** Para un módulo mixto.
- Firma: un comentario con la configuración del plugin `kotlin("plugin.lombok")` y `lombok.config`, y para qué sirve
  (Kotlin ve getters generados por Lombok en clases Java del mismo módulo)
- Casos: si te animas, un módulo de práctica con una clase Java `@Getter` usada desde Kotlin; si no, la explicación.

**23 🟡 Plugins que vienen con kotlinc.** Medirlo.
- Firma: un script (o una prueba) que liste `$(dirname $(which kotlinc))/../lib/*plugin*.jar` con el kotlinc 2.4.21 de
  SDKMAN
- Casos: aparecen allopen, noarg, serialization, power-assert, compose y lombok (anota los que veas); explica por qué
  igual hay que declararlos en Gradle.

**24 🟡 Serialización y valores por defecto.** `encodeDefaults`.
- Firma: el mismo `TransferRequest` con `memo = null` y con `memo = "x"`, con `encodeDefaults` en `true` y en `false`
- Casos: la tabla de los cuatro JSON; explica por qué `false` es el valor por defecto de kotlinx y qué hace Jackson.

**25 🟡 🎤 ¿Por qué un plugin propio casi seguro no carga en 2.5?** Con una prueba.
- Firma: una prueba que lea la versión del compilador en runtime (`KotlinCompilerVersion.VERSION`) y un comentario con las
  clases del plugin que son API interna
- Casos: `2.4.21`. Responde: la API de FIR/IR no tiene garantía de compatibilidad; un plugin de terceros se publica por
  versión exacta de Kotlin (como hacen Compose, KSP1 o Arrow) y la Gradle API de Kotlin rechaza mezclas.

**26 🟡 Un checker de propiedades.** Montos `Double`.
- Firma: `FirPropertyChecker` que avise de una propiedad `Double` cuyo nombre contenga `amount`, `balance` o `price`, en
  una clase anotada `@LedgerModel`
- Casos: `val balance: Double` avisa; `val balanceCents: Long` y `val ratio: Double` no.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 Activar el plugin desde Gradle.** Sin publicar.
- Firma: un subproyecto de práctica `compilerplugins:sample` que use el plugin con
  `dependencies { kotlinCompilerPluginClasspathMain(project(":compilerplugins:fir-plugin")) }`
- Casos: `./gradlew :compilerplugins:sample:compileKotlin` muestra el aviso en la salida de Gradle (captúralo en una
  prueba con `GradleRunner` o documéntalo); explica qué hace `kotlinCompilerPluginClasspath`.

**28 🟠 Un `KotlinCompilerPluginSupportPlugin`.** Como los oficiales.
- Firma: un plugin de Gradle (en `buildSrc` o un *included build* de práctica) que agregue el plugin FIR y una opción
  `ledger { severity = "error" }`, pasada por un `CommandLineProcessor`
- Casos: con `severity = "error"` la entidad `data class` rompe la compilación; con `"warning"`, avisa.

**29 🟠 El caso completo, con tests de posición.** Línea y columna exactas.
- Firma: archivos de ejemplo en `src/test/resources/samples/` con comentarios `// WARNING: JPA_ENTITY_AS_DATA_CLASS` en la
  línea esperada, y una prueba que los compare con los mensajes
- Casos: cada archivo pasa; un aviso de más o de menos falla con la diferencia.

**30 🟠 Código válido del curso, sin avisos.** La prueba negativa.
- Firma: compilar con el plugin activo las clases de `04-data/jpa` (copiadas a los recursos de prueba, sin dependencias
  externas o con stubs)
- Casos: cero avisos del plugin (las entidades del curso no son `data class`).

**31 🟠 🎤 ¿Qué es IR y para qué sirve en un plugin?** Generar código.
- Firma: un `IrGenerationExtension` que agregue a cada clase `@Audited` un `toString` que oculte las propiedades
  `@Secret` (o, más simple, que inserte un `println` al inicio de cada función anotada)
- Casos: la prueba de compilación en memoria corre el código y ve el efecto. Responde en un comentario la diferencia
  entre FIR (análisis, también generación de declaraciones) e IR (cuerpos, backend), y por qué Compose y serialization
  usan los dos.

**32 🟠 Serialización con formato propio.** Un `Encoder`.
- Firma: un formato CSV de una línea (`AbstractEncoder`) para `TransferRequest`
- Casos: `"ACC-1,ACC-2,500,"`; los nulos como campo vacío. Explica por qué el plugin sirve para cualquier formato.

**33 🟠 power-assert en producción.** ¿Sí o no?
- Firma: medir el tamaño de bytecode de `debit` con y sin power-assert en `main` (`javap -c`)
- Casos: anota cuánto crece; decide en un comentario si lo dejarías en `main` (la lección lo activa para mostrarlo).

**34 🟠 all-open por reflexión.** Un proxy de verdad.
- Firma: un proxy con `java.lang.reflect.Proxy` no sirve (es por interfaz): usa ByteBuddy (agrega la dependencia a las
  pruebas) para crear una subclase de `TransferService` que mida `fee`
- Casos: funciona con `@Proxied`; sobre `ReportService` (final) falla al crear la subclase: copia el error.

**35 🟠 Un aviso para `!!`.** Un checker de expresiones.
- Firma: `FirCheckNotNullCallChecker` (o el checker de expresiones que corresponda en 2.4.21) que avise de `!!` en
  archivos de un paquete `…ledger`
- Casos: avisa con línea y columna; fuera del paquete, no.

**36 🟠 Opciones del plugin.** `CommandLineProcessor`.
- Firma: una opción `annotation` para cambiar la anotación que mira el checker (por defecto `jakarta.persistence.Entity`)
- Casos: con `-P plugin:dev.raul.oskar.learning.kotlin.ledger:annotation=javax/persistence/Entity` avisa para `javax`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Generar declaraciones con FIR.** Un miembro nuevo visible.
- Firma: un `FirDeclarationGenerationExtension` que agregue a cada clase `@Money` una función `fun isZero(): Boolean`
  visible desde el mismo módulo, con su cuerpo en IR
- Casos: código del usuario llama a `amount.isZero()` y compila (es lo que KSP no puede hacer).

**38 🔴 Un no-arg propio.** Rehacer el plugin oficial.
- Firma: un plugin que agregue un constructor vacío a las clases `@Persistable`, en IR, que sí corra los inicializadores
- Casos: el constructor existe por reflexión y `status` vale `"OPEN"`; compáralo con no-arg en un comentario.

**39 🔴 El mismo plugin en dos versiones.** 2.4.21 frente a 2.5.0.
- Firma: compila `fir-plugin` contra kotlin-compiler-embeddable 2.5.0 en un proyecto aparte (fuera del composite)
- Casos: anota qué API cambió (o que compila igual) y qué pasa al cargar el jar de 2.4.21 en el compilador 2.5.0.

**40 🔴 Diagnósticos en el IDE.** El plugin en IntelliJ.
- Firma: un documento corto con lo que hace falta para que IntelliJ (modo K2) muestre los diagnósticos de un plugin de
  terceros, con fuentes
- Casos: si se puede en tu versión, una captura o la descripción de lo que viste; si no, por qué.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Plugin propio con FIR.** El diagnóstico del caso como plugin de K2, empaquetado y usado por un módulo de ejemplo.
- Firma: `compilerplugins/fir-plugin/.../fir/practice/` con `MONEY_FROM_DOUBLE` (error al construir `BigDecimal` o un
  `Money` del curso desde un `Double`) y `JPA_ENTITY_AS_DATA_CLASS` (el aviso de la lección, mejorado); un subproyecto
  de ejemplo que lo use desde Gradle (27); `Ex41LedgerPluginTest.kt`
- Reglas: cada diagnóstico con su nombre, severidad, texto y posición; pruebas sobre archivos de ejemplo con los
  diagnósticos esperados anotados; el plugin atado a kotlinc 2.4.21 (documentado).
- **Se verifica con:** pruebas del compilador con los diagnósticos esperados (código, línea y columna) sobre archivos de
  ejemplo, y una prueba de que el código válido del curso compila sin avisos con el plugin activo.

[↑ Volver al índice](#índice)
