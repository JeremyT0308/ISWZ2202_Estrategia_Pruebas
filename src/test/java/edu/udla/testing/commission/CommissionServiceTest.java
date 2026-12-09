package edu.udla.testing.commission;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CommissionServiceTest {
    private final CommissionService service = new CommissionService(new TieredCommissionRateProvider());

    @ParameterizedTest(name = "monto {0} -> comision {1}")
    @CsvSource({
        "999.99, 50.00",  // uno antes del primer limite
        "1000.00, 50.00", // exactamente primer limite
        "1000.01, 70.00", // uno despues del primer limite
        "4999.99, 350.00",// uno antes del segundo limite
        "5000.00, 350.00",// exactamente segundo limite
        "5000.01, 500.00" // uno despues del segundo limite
    })
    @DisplayName("Respeta los limites de los tres tramos")
    void calculatedCommissionUsesCorrectTierAtEveryBoundary(String amount, String expected) {
        // Preparar
        BigDecimal input = new BigDecimal(amount);
        // Ejecutar
        BigDecimal actual = service.calculate(input);
        // Verificar
        assertEquals(new BigDecimal(expected), actual);
    }

    @ParameterizedTest(name = "{0} x 5% redondea a {1}")
    @CsvSource({"0.09, 0.00", "0.10, 0.01", "0.30, 0.02", "0.00, 0.00"})
    @DisplayName("Redondea HALF_UP a dos decimales y admite cero")
    void roundsHalfUpAtTwoDecimals(String amount, String expected) {
        BigDecimal result = service.calculate(new BigDecimal(amount));
        assertEquals(new BigDecimal(expected), result);
        assertEquals(2, result.scale());
    }

    @Test
    @DisplayName("El monto negativo lanza IllegalArgumentException antes de consultar tasa")
    void rejectsNegativeAmountWithoutCallingCollaborator() {
        CommissionRateProvider provider = mock(CommissionRateProvider.class);
        CommissionService withMock = new CommissionService(provider);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> withMock.calculate(new BigDecimal("-0.01")));
        assertTrue(error.getMessage().contains("negativo"));
        verify(provider, never()).rateFor(any());
    }

    @Test
    @DisplayName("El monto null produce NullPointerException antes de consultar tasa")
    void rejectsNullAmount() {
        CommissionRateProvider provider = mock(CommissionRateProvider.class);
        CommissionService withMock = new CommissionService(provider);
        assertThrows(NullPointerException.class, () -> withMock.calculate(null));
        verify(provider, never()).rateFor(any());
    }

    @Test
    @DisplayName("Mockito comprueba la colaboracion con el proveedor de tasas")
    void delegatesToRateProviderAndMultipliesTheRate() {
        CommissionRateProvider provider = mock(CommissionRateProvider.class);
        BigDecimal amount = new BigDecimal("10.00");
        when(provider.rateFor(amount)).thenReturn(new BigDecimal("0.075"));
        CommissionService withMock = new CommissionService(provider);
        BigDecimal result = withMock.calculate(amount);
        assertEquals(new BigDecimal("0.75"), result);
        verify(provider).rateFor(amount);
    }

    @Test
    @DisplayName("Rechaza una tasa nula retornada por el proveedor")
    void rejectsNullRateReturnedByProvider() {
        CommissionRateProvider provider = mock(CommissionRateProvider.class);
        BigDecimal amount = new BigDecimal("100");
        when(provider.rateFor(amount)).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> new CommissionService(provider).calculate(amount));
    }

    @Test
    @DisplayName("Acepta tasa cero y devuelve una comision de cero con dos decimales")
    void acceptsZeroRateWithoutThrowingAndReturnsZeroCommission() {
        // Preparar: cero es una tasa valida; solo las tasas negativas se rechazan.
        CommissionRateProvider provider = mock(CommissionRateProvider.class);
        BigDecimal amount = new BigDecimal("100.00");
        when(provider.rateFor(amount)).thenReturn(new BigDecimal("0.00"));
        CommissionService withMock = new CommissionService(provider);

        // Ejecutar
        BigDecimal commission = withMock.calculate(amount);

        // Verificar: el mutante que sustituye < 0 por <= 0 debe fallar aqui.
        assertEquals(new BigDecimal("0.00"), commission);
        assertEquals(2, commission.scale());
        verify(provider).rateFor(amount);
    }

    @Test
    @DisplayName("Rechaza una tasa negativa retornada por el proveedor")
    void rejectsNegativeRateReturnedByProvider() {
        CommissionRateProvider provider = mock(CommissionRateProvider.class);
        BigDecimal amount = new BigDecimal("100");
        when(provider.rateFor(amount)).thenReturn(new BigDecimal("-0.10"));
        assertThrows(IllegalArgumentException.class,
                () -> new CommissionService(provider).calculate(amount));
    }

    @Test
    @DisplayName("Rechaza un proveedor nulo")
    void rejectsNullProviderInConstructor() {
        assertThrows(NullPointerException.class, () -> new CommissionService(null));
    }
}
