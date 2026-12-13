package dev.raul.oskar.learning.kotlin.gof.java;

import dev.raul.oskar.learning.kotlin.cases.Money;
import dev.raul.oskar.learning.kotlin.cases.Order;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Command + Visitor al estilo Java: cada comando acepta un visitante (doble despacho) y cada operación nueva es una
 * clase que implementa {@link Visitor}. Comparar con gof/Visitor.kt: un {@code sealed interface} y un {@code when}.
 */
public final class CommandsJava {
    private CommandsJava() {
    }

    public interface Visitor<R> {
        R visitPlace(Place command);

        R visitCancel(Cancel command);

        R visitAmend(Amend command);
    }

    public interface Command {
        <R> R accept(Visitor<R> visitor);
    }

    public record Place(Order order) implements Command {
        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitPlace(this);
        }
    }

    public record Cancel(long orderId) implements Command {
        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitCancel(this);
        }
    }

    public record Amend(long orderId, Money price) implements Command {
        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitAmend(this);
        }
    }

    /** La operación "aplicar al libro" como visitante: devuelve un libro nuevo. */
    public static final class Applier implements Visitor<Map<Long, Order>> {
        private final Map<Long, Order> book;

        public Applier(Map<Long, Order> book) {
            this.book = book;
        }

        @Override
        public Map<Long, Order> visitPlace(Place command) {
            Map<Long, Order> next = new LinkedHashMap<>(book);
            next.put(command.order().getId(), command.order());
            return next;
        }

        @Override
        public Map<Long, Order> visitCancel(Cancel command) {
            Map<Long, Order> next = new LinkedHashMap<>(book);
            next.remove(command.orderId());
            return next;
        }

        @Override
        public Map<Long, Order> visitAmend(Amend command) {
            Order current = book.get(command.orderId());
            if (current == null) {
                return book;
            }
            Map<Long, Order> next = new LinkedHashMap<>(book);
            next.put(current.getId(), new Order(current.getId(), current.getSymbol(), current.getSide(), command.price(), current.getQuantity()));
            return next;
        }
    }
}
