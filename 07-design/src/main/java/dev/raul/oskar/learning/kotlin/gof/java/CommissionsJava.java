package dev.raul.oskar.learning.kotlin.gof.java;

import dev.raul.oskar.learning.kotlin.cases.Money;
import dev.raul.oskar.learning.kotlin.cases.Order;
import dev.raul.oskar.learning.kotlin.gof.CommissionRule;

import java.math.BigDecimal;

/**
 * Strategy al estilo Java: una clase por regla, implementando la {@code fun interface} de Kotlin (desde Java es una
 * interfaz de un método más). Comparar con gof/Strategy.kt, donde cada regla es una línea.
 */
public final class CommissionsJava {
    private CommissionsJava() {
    }

    /** Comisión fija de 1.00 en la moneda de la orden. */
    public static final class Flat implements CommissionRule {
        @Override
        public Money commission(Order order) {
            return Money.Companion.of("1.00", order.getPrice().getCurrency());
        }
    }

    /** Un porcentaje del nocional. */
    public static final class Percent implements CommissionRule {
        private final BigDecimal rate;

        public Percent(String rate) {
            this.rate = new BigDecimal(rate);
        }

        @Override
        public Money commission(Order order) {
            return order.getNotional().percent(rate);
        }
    }

    /** Una regla debajo del umbral y otra arriba. */
    public static final class Tiered implements CommissionRule {
        private final Money threshold;
        private final CommissionRule below;
        private final CommissionRule above;

        public Tiered(Money threshold, CommissionRule below, CommissionRule above) {
            this.threshold = threshold;
            this.below = below;
            this.above = above;
        }

        @Override
        public Money commission(Order order) {
            return order.getNotional().compareTo(threshold) < 0 ? below.commission(order) : above.commission(order);
        }
    }
}
