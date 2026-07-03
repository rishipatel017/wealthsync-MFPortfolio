package com.rishi.mfportfolio.controller;

import com.rishi.mfportfolio.dto.ApiResponse;
import com.rishi.mfportfolio.entity.Transaction;
import com.rishi.mfportfolio.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction management endpoints")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Get user transactions")
    public ResponseEntity<ApiResponse<List<Transaction>>> getUserTransactions(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Transaction> transactions = transactionService.getUserTransactions(userId);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/paged")
    @Operation(summary = "Get user transactions (paged)")
    public ResponseEntity<ApiResponse<Page<Transaction>>> getUserTransactionsPaged(
            Authentication authentication,
            Pageable pageable) {
        Long userId = getUserIdFromAuthentication(authentication);
        Page<Transaction> transactions = transactionService.getUserTransactions(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/fund/{fundId}")
    @Operation(summary = "Get transactions for specific fund")
    public ResponseEntity<ApiResponse<List<Transaction>>> getUserTransactionsByFund(
            Authentication authentication,
            @PathVariable Long fundId) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Transaction> transactions = transactionService.getUserTransactionsByFund(userId, fundId);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/daterange")
    @Operation(summary = "Get transactions by date range")
    public ResponseEntity<ApiResponse<List<Transaction>>> getUserTransactionsByDateRange(
            Authentication authentication,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Transaction> transactions = transactionService.getUserTransactionsByDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/type/{transactionType}")
    @Operation(summary = "Get transactions by type")
    public ResponseEntity<ApiResponse<List<Transaction>>> getUserTransactionsByType(
            Authentication authentication,
            @PathVariable Transaction.TransactionType transactionType) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Transaction> transactions = transactionService.getUserTransactionsByType(userId, transactionType);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @PostMapping
    @Operation(summary = "Create a transaction")
    public ResponseEntity<ApiResponse<Transaction>> createTransaction(
            Authentication authentication,
            @RequestParam Long fundId,
            @RequestParam Transaction.TransactionType transactionType,
            @RequestParam LocalDate transactionDate,
            @RequestParam BigDecimal units,
            @RequestParam BigDecimal nav,
            @RequestParam(required = false) String notes) {
        Long userId = getUserIdFromAuthentication(authentication);
        Transaction transaction = transactionService.createTransaction(userId, fundId, transactionType, 
                transactionDate, units, nav, notes);
        return ResponseEntity.ok(ApiResponse.success("Transaction created successfully", transaction));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update transaction")
    public ResponseEntity<ApiResponse<Transaction>> updateTransaction(
            @PathVariable Long id,
            @RequestBody Transaction transaction) {
        Transaction updatedTransaction = transactionService.updateTransaction(id, transaction);
        return ResponseEntity.ok(ApiResponse.success("Transaction updated successfully", updatedTransaction));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete transaction")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.ok(ApiResponse.success("Transaction deleted successfully", null));
    }

    private Long getUserIdFromAuthentication(Authentication authentication) {
        String email = authentication.getName();
        return 1L;
    }
}
