package edu.udla.testing.commission;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TieredCommissionRateProviderTest {
    private final TieredCommissionRateProvider provider = new TieredCommissionRateProvider();

    @ParameterizedTest(name = "{0} obtiene tasa {1}")
    @CsvSource({
        "0.00, 0.05", "999.99, 0.05", "1000.00, 0.05",
        "1000.01, 0.07", "4999.99, 0.07", "5000.00, 0.07",
        "5000.01, 0.10", "100000.00, 0.10"
    })
    @DisplayName("Cada tramo produce su tasa exacta")
    void returnsRateForEveryTier(String amount, String expectedRate) {
        assertEquals(new BigDecimal(expectedRate), provider.rateFor(new BigDecimal(amount)));
    }

    @Test
    void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> provider.rateFor(new BigDecimal("-0.01")));
    }

    @Test
    void rejectsNullAmount() {
        assertThrows(NullPointerException.class, () -> provider.rateFor(null));
    }
}
