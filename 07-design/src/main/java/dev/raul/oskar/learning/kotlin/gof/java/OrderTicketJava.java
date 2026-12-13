package dev.raul.oskar.learning.kotlin.gof.java;

import dev.raul.oskar.learning.kotlin.cases.Money;
import dev.raul.oskar.learning.kotlin.cases.Side;

/** Builder al estilo Java: el objeto inmutable, su Builder con setters encadenados y la validación en build(). */
public final class OrderTicketJava {
    private final String symbol;
    private final Side side;
    private final long quantity;
    private final Money limit;
    private final String timeInForce;

    private OrderTicketJava(Builder b) {
        this.symbol = b.symbol;
        this.side = b.side;
        this.quantity = b.quantity;
        this.limit = b.limit;
        this.timeInForce = b.timeInForce;
    }

    public String symbol() {
        return symbol;
    }

    public Side side() {
        return side;
    }

    public long quantity() {
        return quantity;
    }

    public Money limit() {
        return limit;
    }

    public String timeInForce() {
        return timeInForce;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String symbol;
        private Side side;
        private long quantity;
        private Money limit;
        private String timeInForce = "DAY";

        public Builder symbol(String symbol) {
            this.symbol = symbol;
            return this;
        }

        public Builder side(Side side) {
            this.side = side;
            return this;
        }

        public Builder quantity(long quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder limit(Money limit) {
            this.limit = limit;
            return this;
        }

        public Builder timeInForce(String timeInForce) {
            this.timeInForce = timeInForce;
            return this;
        }

        public OrderTicketJava build() {
            if (symbol == null || symbol.isBlank()) {
                throw new IllegalArgumentException("falta el ticker");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("cantidad debe ser positiva: " + quantity);
            }
            if (side == null) {
                throw new IllegalArgumentException("falta el lado");
            }
            return new OrderTicketJava(this);
        }
    }
}
