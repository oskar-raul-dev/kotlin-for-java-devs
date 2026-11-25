package dev.raul.oskar.learning.kotlin.interop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.raul.oskar.learning.kotlin.basics.Money;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * La API Kotlin de la lección, usada desde Java: lo que las anotaciones @Jvm* le ahorran a quien la llama, y lo que
 * pasa sin ellas. Compila con -Xlint:all -Werror.
 */
class InteropJavaTest {

    @Test
    void staticsWithoutCompanionOrInstance() {
        Money ten = Money.Companion.of("10.00", Money.Companion.getUSD(), java.math.RoundingMode.HALF_EVEN);   // Money no se pensó para Java
        // @JvmStatic. 10.00 × 0.0025 = 0.025, que con HALF_EVEN (redondeo bancario) da 0.02.
        assertEquals(Money.Companion.of("0.02", Money.Companion.getUSD(), java.math.RoundingMode.HALF_EVEN), Fees.fee(ten));
        assertEquals(Fees.fee(ten), Fees.INSTANCE.feeWithoutStatic(ten));   // sin @JvmStatic: por INSTANCE
        assertEquals(25L, Fees.BASIS_POINTS);                               // const val: campo static final

        Rates rates = Rates.of(Map.of("EUR", new BigDecimal("0.92")));     // @JvmStatic en el companion
        assertEquals(new BigDecimal("0.92"), rates.rate("EUR"));
        assertEquals(2, Rates.Companion.parse("EUR=0.92,GBP=0.79").getSize());   // sin @JvmStatic: por Companion
        assertEquals(0, Rates.EMPTY.getSize());                            // @JvmField
        assertEquals("12.34 USD", BankApi.formatCents(1234));             // @file:JvmName
    }

    @Test
    void overloadsInsteadOfDefaultArguments() {
        Money one = Money.Companion.ofCents(100, Money.Companion.getUSD());
        TransferOrder minimal = new TransferOrder("ACC-1", "ACC-2", one);                 // @JvmOverloads
        TransferOrder withMemo = new TransferOrder("ACC-1", "ACC-2", one, "alquiler");
        assertEquals("", minimal.getMemo());
        assertEquals("alquiler", withMemo.getMemo());
        assertEquals("ACC-1", minimal.from);                                              // @JvmField: campo público
        // new TransferOrder("ACC-1", "ACC-2", one, true) no compila ("incompatible types: boolean cannot be converted
        // to String", medido): las sobrecargas quitan desde el final, así que no hay una con (from, to, amount, instant).
    }

    @Test
    void throwsLetsJavaCatchTheCheckedException(@TempDir Path dir) throws IOException {
        Path statement = Files.writeString(dir.resolve("statement.csv"), "ACC-1,100.00\n");
        assertEquals(List.of("ACC-1,100.00"), BankApi.readStatement(statement));
        try {
            BankApi.readStatement(dir.resolve("missing.csv"));
        } catch (IOException e) {                    // compila gracias a @Throws
            assertTrue(e.getMessage().contains("missing.csv"));
        }
        // Con readStatementUnchecked en el try, javac rechaza el catch: "exception IOException is never thrown in body
        // of corresponding try statement" (medido). La excepción igual llega en runtime:
        assertThrows(IOException.class, () -> BankApi.readStatementUnchecked(dir.resolve("missing.csv")));
    }

    @Test
    void defaultMethodsAndRecords() {
        FeePolicy flat = () -> "flat";               // FeePolicy tiene un solo método abstracto: Java acepta una lambda
        Money ten = Money.Companion.ofCents(1000, Money.Companion.getUSD());
        assertEquals(Fees.fee(ten), flat.fee(ten)); // el cuerpo de Kotlin es un método default
        FxQuote quote = new FxQuote("USD/EUR", new BigDecimal("0.92"));
        assertEquals("USD/EUR", quote.pair());      // accesores de record, no getPair()
    }

    @Test
    void readOnlyListsAreMutableForJava() {
        AccountRegistry registry = new AccountRegistry();
        registry.open("ACC-1");
        registry.getAll().add("ACC-9");              // List de Kotlin = java.util.List: Java la modifica sin cast
        assertEquals(List.of("ACC-1", "ACC-9"), registry.getAll());
        registry.getSnapshot().add("ACC-X");         // la copia sí se puede cambiar, pero no toca el registro
        assertEquals(2, registry.getAll().size());
    }
}
