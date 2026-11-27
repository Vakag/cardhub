package com.gopivaka.cardhub.dto;

import com.gopivaka.cardhub.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDto(
        Long id,
        Long cardId,
        String description,
        String category,
        BigDecimal amount,
        String type,
        LocalDateTime transactionDate
) {
    public static TransactionDto from(Transaction tx) {
        return new TransactionDto(
                tx.getId(),
                tx.getCard().getId(),
                tx.getDescription(),
                tx.getCategory(),
                tx.getAmount(),
                tx.getType().name(),
                tx.getTransactionDate()
        );
    }
}
