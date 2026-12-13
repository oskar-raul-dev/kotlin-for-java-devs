package dev.raul.oskar.learning.kotlin.bytecode

import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Cada construcción de `Constructs.kt` leída con `javap` (por `ToolProvider`) o con la reflexión de Java, que es como
 * la ve el código Java. Lo medido aquí es kotlinc 2.4.21 con JVM target 21: otro compilador puede generar otra cosa.
 */
class BytecodeTest {

    private val topLevel by lazy { javap("ConstructsKt", "-p", "-c") }

    /** El cuerpo de un método en una salida de `javap -c` (hasta la línea en blanco). */
    private fun body(listing: String, method: String) = listing.substringAfter(" $method(").substringBefore("\n\n")

    @Test
    fun `a property is a private field plus accessors and JvmField leaves a bare public field`() {
        val listing = javap(Account::class.java)
        assertContains(listing, "private final java.lang.String id;")
        assertContains(listing, "public final java.lang.String getId();")
        assertContains(listing, "public final void setBalanceCents(long);")
        assertContains(listing, "public final java.lang.String currency;")      // @JvmField
        assertFalse("getCurrency" in listing)
    }

    @Test
    fun `lateinit exposes its field and checks on every read`() {
        val listing = javap(Account::class.java, "-p", "-c")
        assertContains(listing, "public java.lang.String owner;")               // el campo queda público (medido)
        assertContains(body(listing, "getOwner"), "throwUninitializedPropertyAccessException")
        val error = assertFailsWith<UninitializedPropertyAccessException> { Account("ACC-1", 100).owner }
        assertEquals("lateinit property owner has not been initialized", error.message)   // no un NPE
        assertFalse(Account("ACC-1", 100).isOwnerKnown())
    }

    @Test
    fun `a const val is copied into the caller and a plain val is read through its getter`() {
        val withConst = body(topLevel, "exceedsTransferLimit")
        assertContains(withConst, "ldc2_w")
        assertContains(withConst, "long 1000000l")
        assertFalse("Limits" in withConst)                                        // cambiar la constante obliga a recompilar a quien la usa
        assertContains(body(topLevel, "exceedsDailyLimit"), "Limits.getDailyCents")
    }

    @Test
    fun `a companion object is a nested class plus a static field and JvmStatic adds a static method`() {
        val outer = javap(TransferId::class.java)
        assertContains(outer, "public static final TransferId\$Companion Companion;")
        assertContains(outer, "public static final TransferId parse(java.lang.String);")   // @JvmStatic
        assertFalse(" of(" in outer)                                                     // sin @JvmStatic: solo en Companion
        val companion = signatures(javap("TransferId\$Companion"))
        assertTrue(companion.contains("public final TransferId of(java.lang.String);"))
        assertTrue(companion.contains("public final TransferId parse(java.lang.String);"))
    }

    @Test
    fun `top-level functions live in a FileKt class unless JvmName renames it`() {
        assertEquals<Any?>(750L, Class.forName("dev.raul.oskar.learning.kotlin.bytecode.Ledgers")
            .getMethod("balanceAfter", Long::class.java, Long::class.java).invoke(null, 1000L, 250L))
        assertFailsWith<ClassNotFoundException> { Class.forName("dev.raul.oskar.learning.kotlin.bytecode.LedgersKt") }
        assertTrue(Modifier.isStatic(Class.forName("dev.raul.oskar.learning.kotlin.bytecode.ConstructsKt")
            .getMethod("fee", Long::class.java, Int::class.java, Long::class.java).modifiers))
    }

    @Test
    fun `default parameters become a synthetic default method with a bit mask and JvmOverloads adds real overloads`() {
        val listing = signatures(javap("ConstructsKt"))
        assertTrue("public static long fee\$default(long, int, long, int, java.lang.Object);" in listing)
        assertFalse(listing.any { it.startsWith("public static final long fee(long);") })   // Java no tiene fee(1000)
        assertTrue("public static final long feeForJava(long);" in listing)
        assertTrue("public static final long feeForJava(long, int);" in listing)
        assertEquals(100L, fee(1_000))                                                       // el mínimo
    }

    @Test
    fun `a data class generates equals hashCode toString componentN and copy, and JvmRecord a real record`() {
        val candle = signatures(javap(Candle::class.java))
        listOf("component1()", "component3()", "copy(java.lang.String, long, long)", "copy\$default(", "toString()", "hashCode()", "equals(java.lang.Object)")
            .forEach { member -> assertTrue(candle.any { member in it }, "falta $member") }
        assertEquals<Class<*>>(Any::class.java, Candle::class.java.superclass)
        assertTrue(TickRecord::class.java.isRecord)
        assertEquals("symbol", TickRecord::class.java.recordComponents.first().name)
        assertContains(javap(TickRecord::class.java), "public final java.lang.String symbol();")
    }

    @Test
    fun `a value class disappears from signatures and mangles the names of functions that take it`() {
        val listing = signatures(javap("ConstructsKt"))
        val deposit = listing.single { "deposit" in it }
        assertTrue(Regex("""public static final long deposit-[\w-]+\(long, long\);""").matches(deposit), deposit)
        // Nullable o genérica: va la caja. La función con Money? también se altera (el nombre depende de los tipos).
        assertTrue(listing.any { Regex("""centsOrZero-[\w-]+\(Money\)""").containsMatchIn(it) })
        assertTrue("public static final long total(java.util.List<Money>);" in listing)
        assertEquals(Money(350), deposit(Money(100), Money(250)))
    }

    @Test
    fun `a when over strings switches on hashCode and then compares with equals`() {
        val code = body(topLevel, "currencyName")
        assertContains(code, "String.hashCode")
        assertContains(code, "lookupswitch")
        assertContains(code, "String.equals")                                          // el mismo esquema que javac
        assertEquals("Euro", currencyName("EUR"))
    }

    @Test
    fun `a lambda is an invokedynamic call site and no class is generated for it`() {
        assertContains(topLevel, "invokedynamic")
        assertContains(topLevel, "withFee\$lambda\$0")                                // el cuerpo, como método privado
        assertContains(withFee.javaClass.name, "\$\$Lambda")                           // clase oculta de LambdaMetafactory
        assertFailsWith<ClassNotFoundException> { Class.forName("dev.raul.oskar.learning.kotlin.bytecode.ConstructsKt\$withFee\$1") }
        assertEquals(listOf(1_100L, 2_100L), applyToAll(listOf(1_000, 2_000), withFee))
    }

    @Test
    fun `public functions check non-null parameters and the NPE from Java names the parameter`() {
        assertContains(body(topLevel, "normalizeAccountId"), "checkNotNullParameter")
        assertFalse("checkNotNullParameter" in body(topLevel, "normalizeQuietly"))   // private: no hace falta
        val method = Class.forName("dev.raul.oskar.learning.kotlin.bytecode.ConstructsKt").getMethod("normalizeAccountId", String::class.java)
        val error = assertFailsWith<InvocationTargetException> { method.invoke(null, null) }.cause
        assertTrue(error is NullPointerException)
        assertEquals(
            "Parameter specified as non-null is null: method dev.raul.oskar.learning.kotlin.bytecode.ConstructsKt.normalizeAccountId, parameter id",
            error.message,
        )
    }

    @Test
    fun `an object whose init throws is unusable forever after`() {
        assertFailsWith<ExceptionInInitializerError> { BrokenRates.usdToEur }
        val second = assertFailsWith<NoClassDefFoundError> { BrokenRates.usdToEur }
        assertContains(second.message!!, "Could not initialize class")
    }

    @Test
    fun `an inline function copies its body into every caller`() {
        val inlined = instructionCount(topLevel, "threeInlined")
        val calls = instructionCount(topLevel, "threeCalls")
        assertTrue(inlined > 3 * calls, "inline: $inlined instrucciones, llamadas: $calls")
        assertEquals(threeInlined(), threeCalls())
    }

    @Test
    fun `the Metadata annotation carries what only Kotlin knows`() {
        val metadata = assertNotNull(Account::class.java.getAnnotation(Metadata::class.java))
        assertEquals(1, metadata.kind)                                                 // 1 = clase; 2 = archivo (FileKt)
        assertTrue("owner" in metadata.data2)                                          // nombres de propiedades
        assertEquals(2, Class.forName("dev.raul.oskar.learning.kotlin.bytecode.ConstructsKt").getAnnotation(Metadata::class.java).kind)
        // La reflexión de Java ve getters y campos, no propiedades: la de Kotlin las arma leyendo esta anotación.
        assertTrue(Account::class.java.declaredMethods.any { it.name == "getId" })
    }
}
