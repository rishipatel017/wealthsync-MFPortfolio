package com.rishi.mfportfolio.service;

import com.rishi.mfportfolio.entity.Fund;
import com.rishi.mfportfolio.entity.Transaction;
import com.rishi.mfportfolio.entity.User;
import com.rishi.mfportfolio.repository.FundRepository;
import com.rishi.mfportfolio.repository.TransactionRepository;
import com.rishi.mfportfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final FundRepository fundRepository;
    private final PortfolioService portfolioService;

    public List<Transaction> getUserTransactions(Long userId) {
        return transactionRepository.findByUserId(userId);
    }

    public Page<Transaction> getUserTransactions(Long userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable);
    }

    public List<Transaction> getUserTransactionsByFund(Long userId, Long fundId) {
        return transactionRepository.findByUserIdAndFundId(userId, fundId);
    }

    public List<Transaction> getUserTransactionsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return transactionRepository.findByUserIdAndDateRange(userId, startDate, endDate);
    }

    public List<Transaction> getUserTransactionsByType(Long userId, Transaction.TransactionType transactionType) {
        return transactionRepository.findByUserIdAndType(userId, transactionType);
    }

    @Transactional
    public Transaction createTransaction(Long userId, Long fundId, Transaction.TransactionType transactionType,
                                         LocalDate transactionDate, BigDecimal units, BigDecimal nav, String notes) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Fund fund = fundRepository.findById(fundId)
                .orElseThrow(() -> new RuntimeException("Fund not found"));

        BigDecimal amount = units.multiply(nav);
        BigDecimal stt = amount.multiply(BigDecimal.valueOf(0.001));

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setFund(fund);
        transaction.setTransactionType(transactionType);
        transaction.setTransactionDate(transactionDate);
        transaction.setUnits(units);
        transaction.setNav(nav);
        transaction.setAmount(amount);
        transaction.setStt(stt);
        transaction.setNotes(notes);
        transaction.setIsSynced(true);

        Transaction savedTransaction = transactionRepository.save(transaction);

        if (transactionType == Transaction.TransactionType.PURCHASE || 
            transactionType == Transaction.TransactionType.SIP_SWITCH ||
            transactionType == Transaction.TransactionType.DIVIDEND_REINVEST) {
            portfolioService.addToPortfolio(userId, fundId, units, nav);
        } else if (transactionType == Transaction.TransactionType.REDEEM) {
            portfolioService.removeFromPortfolio(userId, fundId, units);
        }

        return savedTransaction;
    }

    @Transactional
    public Transaction updateTransaction(Long id, Transaction transactionDetails) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transaction.setTransactionType(transactionDetails.getTransactionType());
        transaction.setTransactionDate(transactionDetails.getTransactionDate());
        transaction.setUnits(transactionDetails.getUnits());
        transaction.setNav(transactionDetails.getNav());
        transaction.setAmount(transactionDetails.getAmount());
        transaction.setNotes(transactionDetails.getNotes());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setIsDeleted(true);
        transactionRepository.save(transaction);
    }

    public Double sumTransactionsByTypeAndDateRange(Long userId, Transaction.TransactionType transactionType,
                                                     LocalDate startDate, LocalDate endDate) {
        return transactionRepository.sumByUserIdAndTypeAndDateRange(userId, transactionType, startDate, endDate);
    }
}
