package com.gopivaka.cardhub.service;

import com.gopivaka.cardhub.dto.CardDto;
import com.gopivaka.cardhub.dto.SummaryDto;
import com.gopivaka.cardhub.exception.ResourceNotFoundException;
import com.gopivaka.cardhub.model.Card;
import com.gopivaka.cardhub.model.Transaction;
import com.gopivaka.cardhub.repository.CardRepository;
import com.gopivaka.cardhub.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransactionRepository transactionRepository;

    private CardService cardService;

    @BeforeEach
    void setUp() {
        cardService = new CardService(cardRepository, transactionRepository);
    }

    @Test
    void getAllCards_mapsEntitiesToDtosWithAvailableCredit() {
        Card card = new Card("Gopi Vaka", "4242", "Visa",
                new BigDecimal("12000.00"), new BigDecimal("2500.00"));
        when(cardRepository.findAll()).thenReturn(List.of(card));

        List<CardDto> result = cardService.getAllCards();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).lastFour()).isEqualTo("4242");
        assertThat(result.get(0).availableCredit()).isEqualByComparingTo("9500.00");
    }

    @Test
    void getCard_throwsWhenCardDoesNotExist() {
        when(cardRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.getCard(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getSummary_totalsThisMonthsSpendingAndPaymentsByCategory() {
        Card card = new Card("Gopi Vaka", "4242", "Visa",
                new BigDecimal("12000.00"), new BigDecimal("350.00"));
        LocalDateTime now = LocalDateTime.now();

        List<Transaction> thisMonth = List.of(
                new Transaction(card, "Whole Foods", "Groceries",
                        new BigDecimal("200.00"), Transaction.Type.DEBIT, now.minusDays(1)),
                new Transaction(card, "Chipotle", "Dining",
                        new BigDecimal("50.00"), Transaction.Type.DEBIT, now.minusDays(2)),
                new Transaction(card, "Target", "Groceries",
                        new BigDecimal("100.00"), Transaction.Type.DEBIT, now.minusDays(3)),
                new Transaction(card, "Payment received", "Payment",
                        new BigDecimal("150.00"), Transaction.Type.CREDIT, now.minusDays(4))
        );

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(transactionRepository.findByCardIdAndTransactionDateBetween(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(thisMonth);

        SummaryDto summary = cardService.getSummary(1L);

        assertThat(summary.totalSpentThisMonth()).isEqualByComparingTo("350.00");
        assertThat(summary.totalPaymentsThisMonth()).isEqualByComparingTo("150.00");
        assertThat(summary.transactionCount()).isEqualTo(4);
        assertThat(summary.spendingByCategory())
                .containsEntry("Groceries", new BigDecimal("300.00"))
                .containsEntry("Dining", new BigDecimal("50.00"));
    }
}
