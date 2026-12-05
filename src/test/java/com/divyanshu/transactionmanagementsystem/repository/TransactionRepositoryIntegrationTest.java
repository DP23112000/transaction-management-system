package com.divyanshu.transactionmanagementsystem.repository;

import com.divyanshu.transactionmanagementsystem.dto.TransactionSummaryResponse;
import com.divyanshu.transactionmanagementsystem.entity.Transaction;
import com.divyanshu.transactionmanagementsystem.enums.TransactionStatus;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TransactionRepositoryIntegrationTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void saveTransaction_shouldPersistAndRetrieveTransaction() {

        Transaction transaction = createTransaction(
                uniqueUserId(),
                new BigDecimal("2500.50"),
                TransactionType.CREDIT,
                TransactionStatus.SUCCESS
        );

        Transaction saved = transactionRepository.save(transaction);

        assertNotNull(saved.getId());

        Transaction retrieved = transactionRepository
                .findById(saved.getId())
                .orElseThrow();

        assertEquals(saved.getId(), retrieved.getId());
        assertEquals(transaction.getUserId(), retrieved.getUserId());
        assertEquals(0, transaction.getAmount().compareTo(retrieved.getAmount()));
        assertEquals(TransactionType.CREDIT, retrieved.getType());
        assertEquals(TransactionStatus.SUCCESS, retrieved.getStatus());
        assertNotNull(retrieved.getCreatedAt());
    }

    @Test
    void findUserTransactions_shouldReturnOnlyTransactionsForRequestedUser() {

        String userId = uniqueUserId();
        String anotherUserId = uniqueUserId();

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("100.00"),
                TransactionType.CREDIT,
                TransactionStatus.SUCCESS
        ));

        transactionRepository.save(createTransaction(
                anotherUserId,
                new BigDecimal("200.00"),
                TransactionType.DEBIT,
                TransactionStatus.SUCCESS
        ));

        Page<Transaction> result =
                transactionRepository.findUserTransactions(
                        userId,
                        null,
                        PageRequest.of(0, 10)
                );

        assertEquals(1, result.getTotalElements());
        assertEquals(userId, result.getContent().getFirst().getUserId());
    }

    @Test
    void findUserTransactions_shouldFilterByTransactionType() {

        String userId = uniqueUserId();

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("500.00"),
                TransactionType.CREDIT,
                TransactionStatus.SUCCESS
        ));

        transactionRepository.save(createTransaction(
                userId,
                new BigDecimal("150.00"),
                TransactionType.DEBIT,
                TransactionStatus.SUCCESS
        ));

        Page<Transaction> result =
                transactionRepository.findUserTransactions(
                        userId,
                        TransactionType.DEBIT,
                        PageRequest.of(0, 10)
                );

        assertEquals(1, result.getTotalElements());
        assertEquals(
                TransactionType.DEBIT,
                result.getContent().getFirst().getType()
        );
    }

    @Test
    void findUserTransactions_shouldRespectPagination() {

        String userId = uniqueUserId();

        for (int i = 1; i <= 5; i++) {
            transactionRepository.save(createTransaction(
                    userId,
                    BigDecimal.valueOf(i * 100L),
                    TransactionType.CREDIT,
                    TransactionStatus.SUCCESS
            ));
        }

        Page<Transaction> firstPage =
                transactionRepository.findUserTransactions(
                        userId,
                        null,
                        PageRequest.of(
                                0,
                                2,
                                Sort.by(Sort.Direction.DESC, "id")
                        )
                );

        Page<Transaction> secondPage =
                transactionRepository.findUserTransactions(
                        userId,
                        null,
                        PageRequest.of(
                                1,
                                2,
                                Sort.by(Sort.Direction.DESC, "id")
                        )
                );

        assertEquals(5, firstPage.getTotalElements());
        assertEquals(2, firstPage.getContent().size());
        assertEquals(2, secondPage.getContent().size());

        assertNotEquals(
                firstPage.getContent().getFirst().getId(),
                secondPage.getContent().getFirst().getId()
        );
    }

    @Test
    void getUserSummary_shouldCalculateCorrectAggregates() {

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

        TransactionSummaryResponse summary =
                transactionRepository.getUserSummary(userId);

        assertEquals(userId, summary.userId());
        assertEquals(3L, summary.totalTransactions());

        assertEquals(
                0,
                new BigDecimal("3000.50")
                        .compareTo(summary.totalCreditAmount())
        );

        assertEquals(
                0,
                new BigDecimal("750.25")
                        .compareTo(summary.totalDebitAmount())
        );

        assertEquals(2L, summary.successfulTransactions());
        assertEquals(1L, summary.failedTransactions());
    }

    @Test
    void getUserSummary_shouldReturnZeroValuesForNewUser() {

        String userId = uniqueUserId();

        TransactionSummaryResponse summary =
                transactionRepository.getUserSummary(userId);

        assertEquals(userId, summary.userId());
        assertEquals(0L, summary.totalTransactions());
        assertEquals(0, BigDecimal.ZERO.compareTo(summary.totalCreditAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(summary.totalDebitAmount()));
        assertEquals(0L, summary.successfulTransactions());
        assertEquals(0L, summary.failedTransactions());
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
