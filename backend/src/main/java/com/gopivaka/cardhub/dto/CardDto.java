package com.gopivaka.cardhub.dto;

import com.gopivaka.cardhub.model.Card;

import java.math.BigDecimal;

public record CardDto(
        Long id,
        String cardholderName,
        String lastFour,
        String network,
        BigDecimal creditLimit,
        BigDecimal currentBalance,
        BigDecimal availableCredit,
        String status
) {
    public static CardDto from(Card card) {
        return new CardDto(
                card.getId(),
                card.getCardholderName(),
                card.getLastFour(),
                card.getNetwork(),
                card.getCreditLimit(),
                card.getCurrentBalance(),
                card.getAvailableCredit(),
                card.getStatus().name()
        );
    }
}
