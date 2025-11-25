package in.gogul.bank.repo;

import in.gogul.bank.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, String> {
    List<Card> findByOwnerUsername(String username);
}
