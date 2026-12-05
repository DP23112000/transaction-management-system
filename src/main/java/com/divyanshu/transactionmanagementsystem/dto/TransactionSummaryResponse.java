package com.divyanshu.transactionmanagementsystem.dto;

import java.math.BigDecimal;

public record TransactionSummaryResponse(

        String userId,
        Long totalTransactions,
        BigDecimal totalCreditAmount,
        BigDecimal totalDebitAmount,
        Long successfulTransactions,
        Long failedTransactions

) {
}
