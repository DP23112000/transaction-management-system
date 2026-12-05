package com.divyanshu.transactionmanagementsystem.controller;

import com.divyanshu.transactionmanagementsystem.dto.CreateTransactionRequest;
import com.divyanshu.transactionmanagementsystem.dto.TransactionResponse;
import com.divyanshu.transactionmanagementsystem.dto.TransactionSummaryResponse;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;
import com.divyanshu.transactionmanagementsystem.service.TransactionService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // 1. Create a transaction
    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> createTransaction(
            @Valid @RequestBody CreateTransactionRequest request
    ) {
        TransactionResponse response =
                transactionService.createTransaction(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get a transaction by ID
    @GetMapping("/transactions/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                transactionService.getTransactionById(id)
        );
    }

    // 3. Get user transaction history
    @GetMapping("/users/{userId}/transactions")
    public ResponseEntity<Page<TransactionResponse>> getUserTransactions(
            @PathVariable String userId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                transactionService.getUserTransactions(
                        userId, type, page, size
                )
        );
    }

    // 4. Get user transaction summary
    @GetMapping("/users/{userId}/transactions/summary")
    public ResponseEntity<TransactionSummaryResponse> getUserSummary(
            @PathVariable String userId
    ) {
        return ResponseEntity.ok(
                transactionService.getUserSummary(userId)
        );
    }
}
