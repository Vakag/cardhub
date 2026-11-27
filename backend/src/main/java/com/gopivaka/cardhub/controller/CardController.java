package com.gopivaka.cardhub.controller;

import com.gopivaka.cardhub.dto.CardDto;
import com.gopivaka.cardhub.dto.SummaryDto;
import com.gopivaka.cardhub.dto.TransactionDto;
import com.gopivaka.cardhub.service.CardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public List<CardDto> getAllCards() {
        return cardService.getAllCards();
    }

    @GetMapping("/{id}")
    public CardDto getCard(@PathVariable Long id) {
        return cardService.getCard(id);
    }

    @GetMapping("/{id}/transactions")
    public List<TransactionDto> getTransactions(@PathVariable Long id) {
        return cardService.getTransactions(id);
    }

    @GetMapping("/{id}/summary")
    public SummaryDto getSummary(@PathVariable Long id) {
        return cardService.getSummary(id);
    }
}
