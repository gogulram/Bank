package in.gogul.bank.service;


import in.gogul.bank.model.Card;
import in.gogul.bank.model.Transaction;
import in.gogul.bank.model.TransactionResponse;
import in.gogul.bank.model.TransactionType;
import in.gogul.bank.model.dto.TransactionRequest;
import in.gogul.bank.repo.CardRepository;
import in.gogul.bank.repo.TransactionRepository;
import in.gogul.bank.util.PinHasher;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final CardRepository cardRepository;
    private final TransactionRepository txRepository;

    public TransactionService(CardRepository cardRepository, TransactionRepository txRepository) {
        this.cardRepository = cardRepository;
        this.txRepository = txRepository;
    }

    @Transactional
    public TransactionResponse process(TransactionRequest req, Authentication auth) {
        // basic validation
        if (req.getCardNumber() == null || req.getPin() == null
                || req.getAmount() == null || req.getType() == null) {
            return new TransactionResponse(false, "Missing required fields", null);
        }
        if (req.getAmount() <= 0) {
            return new TransactionResponse(false, "Amount must be > 0", null);
        }
        if (!"withdraw".equalsIgnoreCase(req.getType())
                && !"topup".equalsIgnoreCase(req.getType())) {
            return new TransactionResponse(false, "Invalid type", null);
        }

        // card range routing (System 1 logic)
        if (!req.getCardNumber().startsWith("4")) {
            return new TransactionResponse(false, "Card range not supported", null);
        }

        Card card = cardRepository.findById(req.getCardNumber()).orElse(null);
        if (card == null) {
            return new TransactionResponse(false, "Invalid card", null);
        }

        // PIN check using SHA-256
        String hashedInput = PinHasher.sha256(req.getPin());
        if (!hashedInput.equals(card.getPinHash())) {
            return new TransactionResponse(false, "Invalid PIN", card.getBalance());
        }

        Transaction tx = new Transaction();
        tx.setCardNumber(card.getCardNumber());
        tx.setAmount(req.getAmount());
        tx.setCreatedAt(LocalDateTime.now());
        tx.setPerformedBy(auth != null ? auth.getName() : "system");

        if ("withdraw".equalsIgnoreCase(req.getType())) {
            tx.setType(TransactionType.WITHDRAW);
            if (card.getBalance() < req.getAmount()) {
                tx.setSuccess(false);
                tx.setReason("Insufficient balance");
                txRepository.save(tx);
                return new TransactionResponse(false, "Insufficient balance", card.getBalance());
            }
            card.setBalance(card.getBalance() - req.getAmount());
        } else {
            tx.setType(TransactionType.TOPUP);
            card.setBalance(card.getBalance() + req.getAmount());
        }

        tx.setSuccess(true);
        tx.setReason("OK");
        cardRepository.save(card);
        txRepository.save(tx);

        return new TransactionResponse(true, "OK", card.getBalance());
    }
}
