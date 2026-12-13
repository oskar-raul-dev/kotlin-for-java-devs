package dev.raul.oskar.learning.kotlin.gof.java;

import java.math.BigDecimal;

/** Singleton al estilo Java: constructor privado, instancia estática y getInstance(). En Kotlin, {@code object FeeSchedule}. */
public final class FeeScheduleJava {
    private static final FeeScheduleJava INSTANCE = new FeeScheduleJava();
    private BigDecimal ratePercent = new BigDecimal("0.5");

    private FeeScheduleJava() {
    }

    public static FeeScheduleJava getInstance() {
        return INSTANCE;
    }

    public BigDecimal getRatePercent() {
        return ratePercent;
    }

    public void setRatePercent(BigDecimal ratePercent) {
        this.ratePercent = ratePercent;
    }
}
