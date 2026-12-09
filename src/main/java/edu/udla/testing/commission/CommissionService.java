package edu.udla.testing.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class CommissionService {
    private final CommissionRateProvider rateProvider;

    public CommissionService(CommissionRateProvider rateProvider) {
        this.rateProvider = Objects.requireNonNull(rateProvider, "rateProvider no puede ser null");
    }

    /** Resultado monetario con 2 decimales y HALF_UP, nunca con double. */
    public BigDecimal calculate(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount no puede ser null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo");
        }
        BigDecimal rate = Objects.requireNonNull(rateProvider.rateFor(amount), "La tasa no puede ser null");
        if (rate.signum() < 0) {
            throw new IllegalArgumentException("La tasa no puede ser negativa");
        }
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
