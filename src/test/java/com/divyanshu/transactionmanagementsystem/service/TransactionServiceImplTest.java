package com.divyanshu.transactionmanagementsystem.service;

import com.divyanshu.transactionmanagementsystem.dto.CreateTransactionRequest;
import com.divyanshu.transactionmanagementsystem.dto.TransactionResponse;
import com.divyanshu.transactionmanagementsystem.dto.TransactionSummaryResponse;
import com.divyanshu.transactionmanagementsystem.entity.Transaction;
import com.divyanshu.transactionmanagementsystem.enums.TransactionStatus;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;
import com.divyanshu.transactionmanagementsystem.exception.TransactionNotFoundException;
import com.divyanshu.transactionmanagementsystem.mapper.TransactionMapper;
import com.divyanshu.transactionmanagementsystem.repository.TransactionRepository;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceImplTest {

    private TransactionRepository transactionRepository;
    private TransactionServiceImpl transactionService;

    private final TransactionMapper transactionMapper =
            new TransactionMapper();

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);

        transactionService = new TransactionServiceImpl(
                transactionRepository,
                transactionMapper
        );
    }

    @Test
    void createTransaction_shouldReturnCreatedTransaction() {

        CreateTransactionRequest request =
                new CreateTransactionRequest(
                        "USER1001",
                        new BigDecimal("2500.50"),
                        TransactionType.CREDIT,
                        TransactionStatus.SUCCESS,
                        LocalDateTime.of(2026, 12, 6, 10, 30)
                );

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> {
                    Transaction transaction = invocation.getArgument(0);
                    transaction.setId(1L);
                    transaction.setCreatedAt(LocalDateTime.now());
                    return transaction;
                });

        TransactionResponse response =
                transactionService.createTransaction(request);

        assertNotNull(response);
        assertEquals(1L, response.transactionId());
        assertEquals("USER1001", response.userId());
        assertEquals(
                new BigDecimal("2500.50"),
                response.amount()
        );
        assertEquals(TransactionType.CREDIT, response.type());
        assertEquals(TransactionStatus.SUCCESS, response.status());

        verify(transactionRepository, times(1))
                .save(any(Transaction.class));
    }

    @Test
    void getTransactionById_shouldReturnExistingTransaction() {

        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setUserId("USER1001");
        transaction.setAmount(new BigDecimal("2500.50"));
        transaction.setType(TransactionType.CREDIT);
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setTransactionDate(
                LocalDateTime.of(2026, 12, 6, 10, 30)
        );
        transaction.setCreatedAt(LocalDateTime.now());

        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(transaction));

        TransactionResponse response =
                transactionService.getTransactionById(1L);

        assertNotNull(response);
        assertEquals(1L, response.transactionId());
        assertEquals("USER1001", response.userId());
        assertEquals(
                new BigDecimal("2500.50"),
                response.amount()
        );

        verify(transactionRepository, times(1))
                .findById(1L);
    }

    @Test
    void createTransaction_shouldRejectZeroAmount() {

        Validator validator =
                Validation.buildDefaultValidatorFactory().getValidator();

        CreateTransactionRequest request =
                new CreateTransactionRequest(
                        "USER1001",
                        BigDecimal.ZERO,
                        TransactionType.CREDIT,
                        TransactionStatus.SUCCESS,
                        LocalDateTime.of(2026, 12, 6, 10, 30)
                );

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().anyMatch(
                        violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("amount")
                )
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getTransactionById_shouldThrowExceptionWhenNotFound() {

        when(transactionRepository.findById(999999L))
                .thenReturn(Optional.empty());

        TransactionNotFoundException exception =
                assertThrows(
                        TransactionNotFoundException.class,
                        () -> transactionService.getTransactionById(999999L)
                );

        assertEquals(
                "Transaction not found with ID: 999999",
                exception.getMessage()
        );

        verify(transactionRepository, times(1))
                .findById(999999L);
    }

    @Test
    void getUserTransactions_shouldReturnPagedHistory() {

        Transaction transaction = createTestTransaction();

        Page<Transaction> transactionPage = new PageImpl<>(
                List.of(transaction),
                Pageable.ofSize(10),
                1
        );

        when(transactionRepository.findUserTransactions(
                eq("USER1001"),
                isNull(),
                any(Pageable.class)
        )).thenReturn(transactionPage);

        Page<TransactionResponse> response =
                transactionService.getUserTransactions(
                        "USER1001", null, 0, 10
                );

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
        assertEquals(1L, response.getContent().getFirst().transactionId());
        assertEquals("USER1001", response.getContent().getFirst().userId());

        ArgumentCaptor<Pageable> pageableCaptor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(transactionRepository).findUserTransactions(
                eq("USER1001"),
                isNull(),
                pageableCaptor.capture()
        );

        Pageable pageable = pageableCaptor.getValue();

        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());
        assertEquals(
                Sort.Direction.DESC,
                Objects.requireNonNull(pageable.getSort().getOrderFor("transactionDate")).getDirection()
        );
        assertEquals(
                Sort.Direction.DESC,
                Objects.requireNonNull(pageable.getSort().getOrderFor("id")).getDirection()
        );
    }

    @Test
    void getUserTransactions_shouldFilterByTransactionType() {

        Transaction transaction = createTestTransaction();
        transaction.setType(TransactionType.DEBIT);

        Page<Transaction> transactionPage =
                new PageImpl<>(List.of(transaction));

        when(transactionRepository.findUserTransactions(
                eq("USER1001"),
                eq(TransactionType.DEBIT),
                any(Pageable.class)
        )).thenReturn(transactionPage);

        Page<TransactionResponse> response =
                transactionService.getUserTransactions(
                        "USER1001",
                        TransactionType.DEBIT,
                        0,
                        10
                );

        assertEquals(1, response.getTotalElements());
        assertEquals(
                TransactionType.DEBIT,
                response.getContent().getFirst().type()
        );

        verify(transactionRepository).findUserTransactions(
                eq("USER1001"),
                eq(TransactionType.DEBIT),
                any(Pageable.class)
        );
    }

    @Test
    void getUserTransactions_shouldReturnEmptyPageWhenNoTransactionsExist() {

        when(transactionRepository.findUserTransactions(
                eq("USER1001"),
                isNull(),
                any(Pageable.class)
        )).thenReturn(Page.empty());

        Page<TransactionResponse> response =
                transactionService.getUserTransactions(
                        "USER1001", null, 0, 10
                );

        assertNotNull(response);
        assertTrue(response.isEmpty());
        assertEquals(0, response.getTotalElements());
    }

    @Test
    void getUserTransactions_shouldRejectBlankUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getUserTransactions(
                        " ", null, 0, 10
                )
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getUserTransactions_shouldRejectNegativePageNumber() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getUserTransactions(
                        "USER1001", null, -1, 10
                )
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getUserTransactions_shouldRejectZeroPageSize() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getUserTransactions(
                        "USER1001", null, 0, 0
                )
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getUserTransactions_shouldRejectPageSizeGreaterThan100() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getUserTransactions(
                        "USER1001", null, 0, 101
                )
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getUserSummary_shouldReturnCorrectSummary() {

        TransactionSummaryResponse expectedSummary =
                new TransactionSummaryResponse(
                        "USER1001",
                        3L,
                        new BigDecimal("3000.50"),
                        new BigDecimal("750.25"),
                        2L,
                        1L
                );

        when(transactionRepository.getUserSummary("USER1001"))
                .thenReturn(expectedSummary);

        TransactionSummaryResponse response =
                transactionService.getUserSummary("USER1001");

        assertNotNull(response);
        assertEquals("USER1001", response.userId());
        assertEquals(3L, response.totalTransactions());
        assertEquals(
                new BigDecimal("3000.50"),
                response.totalCreditAmount()
        );
        assertEquals(
                new BigDecimal("750.25"),
                response.totalDebitAmount()
        );
        assertEquals(2L, response.successfulTransactions());
        assertEquals(1L, response.failedTransactions());

        verify(transactionRepository).getUserSummary("USER1001");
    }

    @Test
    void getUserSummary_shouldRejectBlankUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getUserSummary(" ")
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getUserSummary_shouldReturnZeroAmountsForUserWithoutTransactions() {

        TransactionSummaryResponse emptySummary =
                new TransactionSummaryResponse(
                        "USER2001",
                        0L,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        0L,
                        0L
                );

        when(transactionRepository.getUserSummary("USER2001"))
                .thenReturn(emptySummary);

        TransactionSummaryResponse response =
                transactionService.getUserSummary("USER2001");

        assertEquals(0L, response.totalTransactions());
        assertEquals(BigDecimal.ZERO, response.totalCreditAmount());
        assertEquals(BigDecimal.ZERO, response.totalDebitAmount());
        assertEquals(0L, response.successfulTransactions());
        assertEquals(0L, response.failedTransactions());
    }

    private Transaction createTestTransaction() {

        Transaction transaction = new Transaction();

        transaction.setId(1L);
        transaction.setUserId("USER1001");
        transaction.setAmount(new BigDecimal("2500.50"));
        transaction.setType(TransactionType.CREDIT);
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setTransactionDate(
                LocalDateTime.of(2026, 12, 6, 10, 30)
        );
        transaction.setCreatedAt(
                LocalDateTime.of(2026, 12, 6, 10, 30)
        );

        return transaction;
    }
}
