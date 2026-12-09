package edu.udla.testing.commission;

import java.math.BigDecimal;
import java.util.Objects;

/** Porcentaje unico segun el tramo de importe total (no progresivo). */
public final class TieredCommissionRateProvider implements CommissionRateProvider {
    private static final BigDecimal FIRST_LIMIT = new BigDecimal("1000.00");
    private static final BigDecimal SECOND_LIMIT = new BigDecimal("5000.00");
    private static final BigDecimal FIRST_RATE = new BigDecimal("0.05");
    private static final BigDecimal SECOND_RATE = new BigDecimal("0.07");
    private static final BigDecimal THIRD_RATE = new BigDecimal("0.10");

    @Override
    public BigDecimal rateFor(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount no puede ser null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo");
        }
        if (amount.compareTo(FIRST_LIMIT) <= 0) {
            return FIRST_RATE;
        }
        if (amount.compareTo(SECOND_LIMIT) <= 0) {
            return SECOND_RATE;
        }
        return THIRD_RATE;
    }
}
