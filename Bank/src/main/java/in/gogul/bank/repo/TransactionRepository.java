package in.gogul.bank.repo;

import in.gogul.bank.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByCardNumber(String cardNumber);
    List<Transaction> findByPerformedBy(String username);
}
