package com.gopivaka.cardhub.service;

import com.gopivaka.cardhub.dto.CardDto;
import com.gopivaka.cardhub.dto.SummaryDto;
import com.gopivaka.cardhub.dto.TransactionDto;
import com.gopivaka.cardhub.exception.ResourceNotFoundException;
import com.gopivaka.cardhub.model.Card;
import com.gopivaka.cardhub.model.Transaction;
import com.gopivaka.cardhub.repository.CardRepository;
import com.gopivaka.cardhub.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CardService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    public CardService(CardRepository cardRepository, TransactionRepository transactionRepository) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<CardDto> getAllCards() {
        return cardRepository.findAll().stream()
                .map(CardDto::from)
                .toList();
    }

    public CardDto getCard(Long id) {
        return CardDto.from(findCard(id));
    }

    public List<TransactionDto> getTransactions(Long cardId) {
        findCard(cardId); // 404 if the card does not exist
        return transactionRepository.findByCardIdOrderByTransactionDateDesc(cardId).stream()
                .map(TransactionDto::from)
                .toList();
    }

    public SummaryDto getSummary(Long cardId) {
        Card card = findCard(cardId);

        YearMonth currentMonth = YearMonth.now();
        LocalDateTime from = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime to = currentMonth.atEndOfMonth().atTime(23, 59, 59);

        List<Transaction> thisMonth =
                transactionRepository.findByCardIdAndTransactionDateBetween(cardId, from, to);

        BigDecimal totalSpent = sumByType(thisMonth, Transaction.Type.DEBIT);
        BigDecimal totalPayments = sumByType(thisMonth, Transaction.Type.CREDIT);

        Map<String, BigDecimal> byCategory = thisMonth.stream()
                .filter(tx -> tx.getType() == Transaction.Type.DEBIT)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        return new SummaryDto(
                card.getId(),
                card.getCurrentBalance(),
                card.getAvailableCredit(),
                totalSpent,
                totalPayments,
                thisMonth.size(),
                byCategory
        );
    }

    public Card findCard(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found: " + id));
    }

    private BigDecimal sumByType(List<Transaction> transactions, Transaction.Type type) {
        return transactions.stream()
                .filter(tx -> tx.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
