package edu.udla.testing.commission;

import java.math.BigDecimal;

public interface CommissionRateProvider {
    BigDecimal rateFor(BigDecimal amount);
}
