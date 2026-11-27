package com.gopivaka.cardhub.service;

import com.gopivaka.cardhub.dto.PaymentDto;
import com.gopivaka.cardhub.dto.PaymentRequest;
import com.gopivaka.cardhub.exception.InvalidPaymentException;
import com.gopivaka.cardhub.model.Card;
import com.gopivaka.cardhub.model.Payment;
import com.gopivaka.cardhub.model.Transaction;
import com.gopivaka.cardhub.repository.PaymentRepository;
import com.gopivaka.cardhub.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PaymentServiceTest {

    @Mock
    private CardService cardService;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private TransactionRepository transactionRepository;

    private PaymentService paymentService;
    private Card card;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(cardService, paymentRepository, transactionRepository);
        card = new Card("Gopi Vaka", "4242", "Visa",
                new BigDecimal("12000.00"), new BigDecimal("1000.00"));
        when(cardService.findCard(1L)).thenReturn(card);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void makePayment_reducesBalanceAndReturnsRemainingBalance() {
        PaymentRequest request = new PaymentRequest(1L, new BigDecimal("250.00"), Payment.Method.BANK_ACCOUNT);

        PaymentDto result = paymentService.makePayment(request);

        assertThat(card.getCurrentBalance()).isEqualByComparingTo("750.00");
        assertThat(result.amount()).isEqualByComparingTo("250.00");
        assertThat(result.remainingBalance()).isEqualByComparingTo("750.00");
        assertThat(result.status()).isEqualTo("COMPLETED");
    }

    @Test
    void makePayment_writesAMatchingCreditTransaction() {
        PaymentRequest request = new PaymentRequest(1L, new BigDecimal("100.00"), Payment.Method.BANK_ACCOUNT);

        paymentService.makePayment(request);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(Transaction.Type.CREDIT);
        assertThat(captor.getValue().getAmount()).isEqualByComparingTo("100.00");
        assertThat(captor.getValue().getCategory()).isEqualTo("Payment");
    }

    @Test
    void makePayment_rejectsAmountAboveBalance() {
        PaymentRequest request = new PaymentRequest(1L, new BigDecimal("1500.00"), Payment.Method.BANK_ACCOUNT);

        assertThatThrownBy(() -> paymentService.makePayment(request))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessageContaining("exceeds current balance");

        assertThat(card.getCurrentBalance()).isEqualByComparingTo("1000.00");
    }
}
