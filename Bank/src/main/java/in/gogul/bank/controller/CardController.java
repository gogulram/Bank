// src/main/java/com/example/bankpoc/controller/CardController.java
package in.gogul.bank.controller;


import in.gogul.bank.model.Card;
import in.gogul.bank.repo.CardRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CardController {

    private final CardRepository cardRepository;

    public CardController(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    // Admin: list all cards
    @GetMapping("/admin/cards")
    public List<Card> allCards() {
        return cardRepository.findAll();
    }

    // Customer: own cards
    @GetMapping("/customer/cards")
    public List<Card> myCards(Authentication auth) {
        return cardRepository.findByOwnerUsername(auth.getName());
    }
}
