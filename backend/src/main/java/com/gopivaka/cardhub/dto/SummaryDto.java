package com.gopivaka.cardhub.dto;

import java.math.BigDecimal;
import java.util.Map;

public record SummaryDto(
        Long cardId,
        BigDecimal currentBalance,
        BigDecimal availableCredit,
        BigDecimal totalSpentThisMonth,
        BigDecimal totalPaymentsThisMonth,
        long transactionCount,
        Map<String, BigDecimal> spendingByCategory
) {
}
