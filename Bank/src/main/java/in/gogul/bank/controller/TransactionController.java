// src/main/java/com/example/bankpoc/controller/TransactionController.java
package in.gogul.bank.controller;


import in.gogul.bank.model.Transaction;
import in.gogul.bank.model.TransactionResponse;
import in.gogul.bank.model.dto.TransactionRequest;
import in.gogul.bank.repo.TransactionRepository;
import in.gogul.bank.service.TransactionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService txService;
    private final TransactionRepository txRepository;

    public TransactionController(TransactionService txService, TransactionRepository txRepository) {
        this.txService = txService;
        this.txRepository = txRepository;
    }

    @PostMapping("/transactions")
    public TransactionResponse doTransaction(@RequestBody TransactionRequest req,
                                             Authentication auth) {
        return txService.process(req, auth);
    }

    @GetMapping("/admin/transactions")
    public List<Transaction> allTransactions() {
        return txRepository.findAll();
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/transactions")
    public List<Transaction> myTransactions(Authentication auth) {
        return txRepository.findByPerformedBy(auth.getName());
    }
}
