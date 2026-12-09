package edu.udla.testing.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    /** Between es inclusivo: start <= createdAt <= end. */
    List<PaymentTransaction> findByCreatedAtBetweenOrderByCreatedAtAsc(
            LocalDateTime start, LocalDateTime end);
}
