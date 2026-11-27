package com.gopivaka.cardhub.dto;

import com.gopivaka.cardhub.model.Payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(
        Long id,
        Long cardId,
        BigDecimal amount,
        String method,
        String status,
        LocalDateTime paymentDate,
        BigDecimal remainingBalance
) {
    public static PaymentDto from(Payment payment) {
        return new PaymentDto(
                payment.getId(),
                payment.getCard().getId(),
                payment.getAmount(),
                payment.getMethod().name(),
                payment.getStatus().name(),
                payment.getPaymentDate(),
                payment.getCard().getCurrentBalance()
        );
    }
}
