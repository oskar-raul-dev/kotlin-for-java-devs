package dev.raul.oskar.learning.kotlin.interop;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Cliente de tasas de cambio heredado, anotado con JSpecify. {@code @NullMarked}: todo lo que no diga
 * {@code @Nullable} es no nulo, y Kotlin lo ve así (no como platform type). {@code findRate} devuelve un
 * {@code BigDecimal?} real; {@code fetchRate} lanza una excepción comprobada.
 */
@NullMarked
public class LegacyFxClient {
    private final Map<String, BigDecimal> rates;

    public LegacyFxClient(Map<String, BigDecimal> rates) {
        this.rates = Map.copyOf(rates);
    }

    /** La tasa para "USD/EUR", o null si no la tiene. */
    public @Nullable BigDecimal findRate(String from, String to) {
        return rates.get(from + "/" + to);
    }

    /** La tasa, o IOException si el servicio no la tiene (como un timeout del sistema viejo). */
    public BigDecimal fetchRate(String from, String to) throws IOException {
        BigDecimal rate = findRate(from, to);
        if (rate == null) {
            throw new IOException("sin tasa para " + from + "/" + to);
        }
        return rate;
    }
}
