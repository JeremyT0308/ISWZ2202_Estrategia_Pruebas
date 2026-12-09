package edu.udla.testing.transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class TransactionRepositoryPostgresTest {
    private static final LocalDateTime FROM = LocalDateTime.parse("2026-12-02T00:00:00");
    private static final LocalDateTime TO = LocalDateTime.parse("2026-12-08T23:59:59");

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired private TransactionRepository repository;

    @Test
    @DisplayName("Postgres real: mismo test de limites, interior y exterior que H2")
    void returnsOnlyTransactionsInsideAndOnInclusiveDateBoundaries() {
        // Preparar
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
