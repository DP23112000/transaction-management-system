package com.divyanshu.transactionmanagementsystem.dto;

import com.divyanshu.transactionmanagementsystem.enums.TransactionStatus;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(

        Long transactionId,
        String userId,
        BigDecimal amount,
        TransactionType type,
        TransactionStatus status,
        LocalDateTime transactionDate,
        LocalDateTime createdAt

) {
}
