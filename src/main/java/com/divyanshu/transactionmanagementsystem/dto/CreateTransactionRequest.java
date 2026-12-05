package com.divyanshu.transactionmanagementsystem.dto;

import com.divyanshu.transactionmanagementsystem.enums.TransactionStatus;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateTransactionRequest(

        @NotBlank(message = "User ID is required")
        @Size(max = 100, message = "User ID cannot exceed 100 characters")
        String userId,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.00", inclusive = false,
                message = "Amount must be greater than zero")
        @Digits(integer = 17, fraction = 2,
                message = "Amount must have at most 17 integer digits and 2 decimal places")
        BigDecimal amount,

        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @NotNull(message = "Transaction status is required")
        TransactionStatus status,

        @NotNull(message = "Transaction date is required")
        LocalDateTime transactionDate

) {
}