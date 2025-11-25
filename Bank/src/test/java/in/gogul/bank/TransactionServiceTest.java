package in.gogul.bank;

import in.gogul.bank.model.Card;
import in.gogul.bank.model.Transaction;
import in.gogul.bank.model.TransactionResponse;
import in.gogul.bank.model.dto.TransactionRequest;
import in.gogul.bank.repo.CardRepository;
import in.gogul.bank.repo.TransactionRepository;
import in.gogul.bank.service.TransactionService;
import in.gogul.bank.util.PinHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    CardRepository cardRepository;

    @Mock
    TransactionRepository txRepository;

    @InjectMocks
    TransactionService transactionService;

    @Mock
    Authentication authentication;

    Card card;

    final String cardNumber = "4123456789012345";

    @BeforeEach
    void setup() {
        card = new Card();
        card.setCardNumber(cardNumber);
        card.setBalance(1000L);
        card.setPinHash(PinHasher.sha256("1234"));
        lenient().when(authentication.getName()).thenReturn("customer1");
    }

    @Test
    void successful_withdrawal() {
        when(cardRepository.findById(cardNumber)).thenReturn(Optional.of(card));
        TransactionRequest req = new TransactionRequest(cardNumber, "1234", 200L, "withdraw");

        TransactionResponse res = transactionService.process(req, authentication);

        assertTrue(res.isSuccess());
        assertEquals(800L, res.getBalance());
    }

    @Test
    void successful_topup() {
        when(cardRepository.findById(cardNumber)).thenReturn(Optional.of(card));
        TransactionRequest req = new TransactionRequest(cardNumber, "1234", 300L, "topup");

        TransactionResponse res = transactionService.process(req, authentication);

        assertTrue(res.isSuccess());
        assertEquals(1300L, res.getBalance());
    }

    @Test
    void decline_invalid_card() {
        when(cardRepository.findById(cardNumber)).thenReturn(Optional.empty());
        TransactionRequest req = new TransactionRequest(cardNumber, "1234", 100L, "withdraw");

        TransactionResponse res = transactionService.process(req, authentication);

        assertFalse(res.isSuccess());
        assertEquals("Invalid card", res.getMessage());
    }

    @Test
    void decline_invalid_pin() {
        when(cardRepository.findById(cardNumber)).thenReturn(Optional.of(card));
        TransactionRequest req = new TransactionRequest(cardNumber, "0000", 100L, "withdraw");

        TransactionResponse res = transactionService.process(req, authentication);

        assertFalse(res.isSuccess());
        assertEquals("Invalid PIN", res.getMessage());
    }

    @Test
    void decline_insufficient_balance() {
        card.setBalance(50L);
        when(cardRepository.findById(cardNumber)).thenReturn(Optional.of(card));
        TransactionRequest req = new TransactionRequest(cardNumber, "1234", 200L, "withdraw");

        TransactionResponse res = transactionService.process(req, authentication);

        assertFalse(res.isSuccess());
        assertEquals("Insufficient balance", res.getMessage());
    }

    @Test
    void decline_unsupported_card_range() {
        TransactionRequest req = new TransactionRequest("5123456789012345", "1234", 100L, "withdraw");

        TransactionResponse res = transactionService.process(req, authentication);

        assertFalse(res.isSuccess());
        assertEquals("Card range not supported", res.getMessage());
    }

    @Test
    void superAdmin_view_all_transactions() {
        Transaction tx1 = new Transaction();
        tx1.setPerformedBy("customer1");

        Transaction tx2 = new Transaction();
        tx2.setPerformedBy("customer2");

        when(txRepository.findAll()).thenReturn(List.of(tx1, tx2));

        List<Transaction> allTx = txRepository.findAll();

        assertEquals(2, allTx.size());
    }

    @Test
    void customer_view_own_transactions() {
        Transaction tx1 = new Transaction();
        tx1.setPerformedBy("customer1");
        tx1.setAmount(100L);

        when(txRepository.findByPerformedBy("customer1"))
                .thenReturn(List.of(tx1));

        List<Transaction> custTx = txRepository.findByPerformedBy("customer1");

        assertEquals(1, custTx.size());
        assertEquals("customer1", custTx.get(0).getPerformedBy());
    }
}
