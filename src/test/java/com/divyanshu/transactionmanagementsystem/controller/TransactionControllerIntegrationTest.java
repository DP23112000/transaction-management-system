package com.divyanshu.transactionmanagementsystem.controller;

import com.divyanshu.transactionmanagementsystem.entity.Transaction;
import com.divyanshu.transactionmanagementsystem.enums.TransactionStatus;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;
import com.divyanshu.transactionmanagementsystem.repository.TransactionRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void createTransaction_shouldReturnCreatedResponse() throws Exception {

        String userId = uniqueUserId();

        String requestBody = """
                {
                    "userId": "%s",
                    "amount": 2500.50,
                    "type": "CREDIT",
                    "status": "SUCCESS",
                    "transactionDate": "2026-12-06T10:30:00"
                }
                """.formatted(userId);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").exists())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.amount").value(2500.50))
                .andExpect(jsonPath("$.type").value("CREDIT"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void getTransactionById_shouldReturnExistingTransaction() throws Exception {

        Transaction transaction = transactionRepository.save(
                createTransaction(
                        uniqueUserId(),
                        new BigDecimal("1500.00"),
                        TransactionType.CREDIT,
                        TransactionStatus.SUCCESS
                )
        );

        mockMvc.perform(get("/api/v1/transactions/{id}", transaction.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value(
                        transaction.getId()
                ))
                .andExpect(jsonPath("$.userId").value(
                        transaction.getUserId()
                ))
                .andExpect(jsonPath("$.amount").value(1500.00))
                .andExpect(jsonPath("$.type").value("CREDIT"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void getTransactionById_shouldReturnNotFoundForUnknownId() throws Exception {

        mockMvc.perform(get("/api/v1/transactions/{id}", 999999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void getUserTransactions_shouldReturnPagedHistory() throws Exception {

        String userId = uniqueUserId();

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("100.00"),
                TransactionType.CREDIT,
                TransactionStatus.SUCCESS
        ));

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("200.00"),
                TransactionType.DEBIT,
                TransactionStatus.SUCCESS
        ));

        mockMvc.perform(get("/api/v1/users/{userId}/transactions", userId)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getUserTransactions_shouldFilterByType() throws Exception {

        String userId = uniqueUserId();

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("100.00"),
                TransactionType.CREDIT,
                TransactionStatus.SUCCESS
        ));

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("200.00"),
                TransactionType.DEBIT,
                TransactionStatus.SUCCESS
        ));

        mockMvc.perform(get("/api/v1/users/{userId}/transactions", userId)
                        .param("type", "DEBIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].type").value("DEBIT"));
    }

    @Test
    void getUserTransactions_shouldRejectInvalidPageNumber() throws Exception {

        mockMvc.perform(get(
                        "/api/v1/users/{userId}/transactions",
                        uniqueUserId()
                ).param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUserTransactions_shouldRejectInvalidTransactionType() throws Exception {

        mockMvc.perform(get(
                        "/api/v1/users/{userId}/transactions",
                        uniqueUserId()
                ).param("type", "TRANSFER"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUserSummary_shouldReturnCorrectSummary() throws Exception {

        String userId = uniqueUserId();

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("2500.50"),
                TransactionType.CREDIT,
                TransactionStatus.SUCCESS
        ));

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("750.25"),
                TransactionType.DEBIT,
                TransactionStatus.SUCCESS
        ));

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("500.00"),
                TransactionType.CREDIT,
                TransactionStatus.FAILED
        ));

        mockMvc.perform(get(
                        "/api/v1/users/{userId}/transactions/summary",
                        userId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.totalTransactions").value(3))
                .andExpect(jsonPath("$.totalCreditAmount").value(3000.50))
                .andExpect(jsonPath("$.totalDebitAmount").value(750.25))
                .andExpect(jsonPath("$.successfulTransactions").value(2))
                .andExpect(jsonPath("$.failedTransactions").value(1));
    }

    @Test
    void createTransaction_shouldRejectZeroAmount() throws Exception {

        String requestBody = """
                {
                    "userId": "%s",
                    "amount": 0,
                    "type": "CREDIT",
                    "status": "SUCCESS",
                    "transactionDate": "2026-12-06T10:30:00"
                }
                """.formatted(uniqueUserId());

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.amount").exists());
    }

    @Test
    void createTransaction_shouldRejectMissingUserId() throws Exception {

        String requestBody = """
                {
                    "amount": 100.00,
                    "type": "CREDIT",
                    "status": "SUCCESS",
                    "transactionDate": "2026-12-06T10:30:00"
                }
                """;

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    private Transaction createTransaction(
            String userId,
            BigDecimal amount,
            TransactionType type,
            TransactionStatus status
    ) {

        Transaction transaction = new Transaction();

        transaction.setUserId(userId);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setStatus(status);
        transaction.setTransactionDate(LocalDateTime.now());

        return transaction;
    }

    private String uniqueUserId() {
        return "TEST_" + UUID.randomUUID();
    }
}
