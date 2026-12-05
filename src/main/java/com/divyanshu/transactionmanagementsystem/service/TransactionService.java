package com.divyanshu.transactionmanagementsystem.service;

import com.divyanshu.transactionmanagementsystem.dto.CreateTransactionRequest;
import com.divyanshu.transactionmanagementsystem.dto.TransactionResponse;
import com.divyanshu.transactionmanagementsystem.dto.TransactionSummaryResponse;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;
import org.springframework.data.domain.Page;

public interface TransactionService {

    TransactionResponse createTransaction(
            CreateTransactionRequest request
    );

    TransactionResponse getTransactionById(Long transactionId);

    Page<TransactionResponse> getUserTransactions(
            String userId,
            TransactionType type,
            int page,
            int size
    );

    TransactionSummaryResponse getUserSummary(String userId);
}