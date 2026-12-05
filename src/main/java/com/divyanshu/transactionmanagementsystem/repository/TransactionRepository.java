package com.divyanshu.transactionmanagementsystem.repository;

import com.divyanshu.transactionmanagementsystem.dto.TransactionSummaryResponse;
import com.divyanshu.transactionmanagementsystem.entity.Transaction;
import com.divyanshu.transactionmanagementsystem.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    @Query("""
        SELECT t
        FROM Transaction t
        WHERE t.userId = :userId
        AND (:type IS NULL OR t.type = :type)
        """)
    Page<Transaction> findUserTransactions(
            @Param("userId") String userId,
            @Param("type") TransactionType type,
            Pageable pageable
    );

    @Query("""
        SELECT new com.divyanshu.transactionmanagementsystem.dto.TransactionSummaryResponse(
            :userId,
            COUNT(t),
            COALESCE(
                SUM(CASE WHEN t.type = com.divyanshu.transactionmanagementsystem.enums.TransactionType.CREDIT
                         THEN t.amount ELSE 0 END), 0
            ),
            COALESCE(
                SUM(CASE WHEN t.type = com.divyanshu.transactionmanagementsystem.enums.TransactionType.DEBIT
                         THEN t.amount ELSE 0 END), 0
            ),
            COUNT(CASE WHEN t.status = com.divyanshu.transactionmanagementsystem.enums.TransactionStatus.SUCCESS
                       THEN t.id ELSE NULL END),
            COUNT(CASE WHEN t.status = com.divyanshu.transactionmanagementsystem.enums.TransactionStatus.FAILED
                       THEN t.id ELSE NULL END)
        )
        FROM Transaction t
        WHERE t.userId = :userId
        """)
    TransactionSummaryResponse getUserSummary(
            @Param("userId") String userId
    );
}