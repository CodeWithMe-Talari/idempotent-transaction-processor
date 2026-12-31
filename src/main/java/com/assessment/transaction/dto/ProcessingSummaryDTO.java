package com.assessment.transaction.dto;

public record ProcessingSummaryDTO(
        long totalTransactions,
        long received,
        long processing,
        long processed,
        long pending,
        long retryPending,
        long failed,
        long duplicate
) {
}