package edu.udla.testing.transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class TransactionRepositoryH2Test {
    private static final LocalDateTime FROM = LocalDateTime.parse("2026-12-02T00:00:00");
    private static final LocalDateTime TO = LocalDateTime.parse("2026-12-08T23:59:59");

    @Autowired private TransactionRepository repository;

    @Test
    @DisplayName("H2: BETWEEN incluye ambos limites y excluye fechas externas")
    void returnsOnlyTransactionsInsideAndOnInclusiveDateBoundaries() {
        // Preparar: dos afuera, dos extremos y una adentro
        save("BEFORE", "2026-12-01T23:59:59");
        save("START", "2026-12-02T00:00:00");
        save("INSIDE", "2026-12-05T12:30:00");
        save("END", "2026-12-08T23:59:59");
        save("AFTER", "2026-12-09T00:00:00");
        repository.flush();
        // Ejecutar
        List<String> references = repository.findByCreatedAtBetweenOrderByCreatedAtAsc(FROM, TO)
                .stream().map(PaymentTransaction::getReference).toList();
        // Verificar
        assertEquals(List.of("START", "INSIDE", "END"), references);
    }

    private void save(String ref, String date) {
        repository.save(new PaymentTransaction(ref, new BigDecimal("15.00"), LocalDateTime.parse(date)));
    }
}
