package dev.raul.oskar.learning.kotlin.interop;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Catálogo de monedas heredado, sin anotaciones de nulabilidad. Desde Kotlin, {@code currencyName} devuelve un
 * platform type {@code String!}: el compilador no sabe si puede ser null y deja decidir a quien lo recibe.
 */
public class LegacyRateTable {
    private final Map<String, String> names = new TreeMap<>(Map.of("USD", "US Dollar", "EUR", "Euro", "GBP", "Pound Sterling"));

    /** Devuelve null si no conoce el código (el contrato está solo en este comentario). */
    public String currencyName(String code) {
        return names.get(code);
    }

    /** Una lista nueva y mutable en cada llamada: Kotlin la ve como {@code (Mutable)List<String!>!}. */
    public List<String> codes() {
        return new ArrayList<>(names.keySet());
    }
}
