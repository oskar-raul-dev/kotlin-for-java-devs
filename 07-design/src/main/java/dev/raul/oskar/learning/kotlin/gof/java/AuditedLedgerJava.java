package dev.raul.oskar.learning.kotlin.gof.java;

import dev.raul.oskar.learning.kotlin.cases.Money;
import dev.raul.oskar.learning.kotlin.gof.Ledger;

import java.util.List;
import java.util.Set;

/**
 * Decorator al estilo Java: implementa la interfaz y reenvía a mano cada método, también los que no decora. Si la
 * interfaz gana un método, hay que acordarse de reenviarlo aquí. Comparar con {@code AuditedLedger} (Kotlin, {@code by}).
 */
public final class AuditedLedgerJava implements Ledger {
    private final Ledger inner;
    private final List<String> audit;

    public AuditedLedgerJava(Ledger inner, List<String> audit) {
        this.inner = inner;
        this.audit = audit;
    }

    @Override
    public void post(String account, Money amount) {
        audit.add("POST " + account + " " + amount);
        inner.post(account, amount);
    }

    @Override
    public Money balance(String account) {
        return inner.balance(account);
    }

    @Override
    public Set<String> accounts() {
        return inner.accounts();
    }
}
