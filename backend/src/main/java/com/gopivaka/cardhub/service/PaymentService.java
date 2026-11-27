package com.gopivaka.cardhub.service;

import com.gopivaka.cardhub.dto.PaymentDto;
import com.gopivaka.cardhub.dto.PaymentRequest;
import com.gopivaka.cardhub.exception.InvalidPaymentException;
import com.gopivaka.cardhub.model.Card;
import com.gopivaka.cardhub.model.Payment;
import com.gopivaka.cardhub.model.Transaction;
import com.gopivaka.cardhub.repository.PaymentRepository;
import com.gopivaka.cardhub.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final CardService cardService;
    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;

    public PaymentService(CardService cardService,
                          PaymentRepository paymentRepository,
                          TransactionRepository transactionRepository) {
        this.cardService = cardService;
        this.paymentRepository = paymentRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Records a payment against a card: lowers the balance and writes a matching
     * CREDIT transaction so the payment shows up in the card's activity feed.
     * The whole operation is one transaction — it either completes fully or not at all.
     */
    @Transactional
    public PaymentDto makePayment(PaymentRequest request) {
        Card card = cardService.findCard(request.cardId());

        if (card.getStatus() != Card.Status.ACTIVE) {
            throw new InvalidPaymentException("Card is not active: " + card.getId());
        }
        if (request.amount().compareTo(card.getCurrentBalance()) > 0) {
            throw new InvalidPaymentException(
                    "Payment amount " + request.amount() + " exceeds current balance " + card.getCurrentBalance());
        }

        card.setCurrentBalance(card.getCurrentBalance().subtract(request.amount()));

        Payment payment = paymentRepository.save(new Payment(card, request.amount(), request.method()));

        transactionRepository.save(new Transaction(
                card,
                "Payment received — thank you",
                "Payment",
                request.amount(),
                Transaction.Type.CREDIT,
                LocalDateTime.now()
        ));

        return PaymentDto.from(payment);
    }
}
