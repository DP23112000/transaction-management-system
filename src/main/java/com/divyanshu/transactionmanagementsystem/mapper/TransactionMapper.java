package com.divyanshu.transactionmanagementsystem.mapper;

import com.divyanshu.transactionmanagementsystem.dto.CreateTransactionRequest;
import com.divyanshu.transactionmanagementsystem.dto.TransactionResponse;
import com.divyanshu.transactionmanagementsystem.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public Transaction toEntity(CreateTransactionRequest request) {

        Transaction transaction = new Transaction();

        transaction.setUserId(request.userId());
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setStatus(request.status());
        transaction.setTransactionDate(request.transactionDate());

        return transaction;
    }

    public TransactionResponse toResponse(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getUserId(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getStatus(),
                transaction.getTransactionDate(),
                transaction.getCreatedAt()
        );
    }
}
