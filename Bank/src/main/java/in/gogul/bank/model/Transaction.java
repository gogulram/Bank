
package in.gogul.bank.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cardNumber;

    private Long amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type; // WITHDRAW or TOPUP

    private LocalDateTime createdAt;

    private boolean success;

    private String reason;

    private String performedBy; // username
}
