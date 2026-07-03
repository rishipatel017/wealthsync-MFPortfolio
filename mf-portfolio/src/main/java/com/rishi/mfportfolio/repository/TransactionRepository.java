package com.rishi.mfportfolio.repository;

import com.rishi.mfportfolio.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByUserIdAndFundId(Long userId, Long fundId);

    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.isDeleted = false " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate")
    List<Transaction> findByUserIdAndDateRange(@Param("userId") Long userId,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.isDeleted = false " +
           "AND t.transactionType = :transactionType")
    List<Transaction> findByUserIdAndType(@Param("userId") Long userId,
                                          @Param("transactionType") Transaction.TransactionType transactionType);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.isDeleted = false " +
           "AND t.transactionType = :transactionType AND t.transactionDate BETWEEN :startDate AND :endDate")
    Double sumByUserIdAndTypeAndDateRange(@Param("userId") Long userId,
                                           @Param("transactionType") Transaction.TransactionType transactionType,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}
