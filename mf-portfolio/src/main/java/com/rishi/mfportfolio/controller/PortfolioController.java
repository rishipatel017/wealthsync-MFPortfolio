package com.rishi.mfportfolio.controller;

import com.rishi.mfportfolio.dto.ApiResponse;
import com.rishi.mfportfolio.entity.Portfolio;
import com.rishi.mfportfolio.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
@Tag(name = "Portfolio", description = "Portfolio management endpoints")
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping
    @Operation(summary = "Get user portfolio")
    public ResponseEntity<ApiResponse<List<Portfolio>>> getUserPortfolio(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Portfolio> portfolio = portfolioService.getUserPortfolio(userId);
        return ResponseEntity.ok(ApiResponse.success(portfolio));
    }

    @GetMapping("/fund/{fundId}")
    @Operation(summary = "Get user portfolio for specific fund")
    public ResponseEntity<ApiResponse<Portfolio>> getUserPortfolioByFund(
            Authentication authentication,
            @PathVariable Long fundId) {
        Long userId = getUserIdFromAuthentication(authentication);
        Portfolio portfolio = portfolioService.getUserPortfolioByFund(userId, fundId);
        return ResponseEntity.ok(ApiResponse.success(portfolio));
    }

    @GetMapping("/watchlist")
    @Operation(summary = "Get user watchlist")
    public ResponseEntity<ApiResponse<List<Portfolio>>> getUserWatchlist(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Portfolio> watchlist = portfolioService.getUserWatchlist(userId);
        return ResponseEntity.ok(ApiResponse.success(watchlist));
    }

    @PostMapping("/add")
    @Operation(summary = "Add to portfolio")
    public ResponseEntity<ApiResponse<Portfolio>> addToPortfolio(
            Authentication authentication,
            @RequestParam Long fundId,
            @RequestParam BigDecimal units,
            @RequestParam BigDecimal nav) {
        Long userId = getUserIdFromAuthentication(authentication);
        Portfolio portfolio = portfolioService.addToPortfolio(userId, fundId, units, nav);
        return ResponseEntity.ok(ApiResponse.success("Added to portfolio successfully", portfolio));
    }

    @PostMapping("/redeem")
    @Operation(summary = "Redeem from portfolio")
    public ResponseEntity<ApiResponse<Portfolio>> removeFromPortfolio(
            Authentication authentication,
            @RequestParam Long fundId,
            @RequestParam BigDecimal units) {
        Long userId = getUserIdFromAuthentication(authentication);
        Portfolio portfolio = portfolioService.removeFromPortfolio(userId, fundId, units);
        return ResponseEntity.ok(ApiResponse.success("Redeemed successfully", portfolio));
    }

    @PostMapping("/watchlist/add")
    @Operation(summary = "Add to watchlist")
    public ResponseEntity<ApiResponse<Portfolio>> addToWatchlist(
            Authentication authentication,
            @RequestParam Long fundId) {
        Long userId = getUserIdFromAuthentication(authentication);
        Portfolio portfolio = portfolioService.addToWatchlist(userId, fundId);
        return ResponseEntity.ok(ApiResponse.success("Added to watchlist successfully", portfolio));
    }

    @PostMapping("/watchlist/remove")
    @Operation(summary = "Remove from watchlist")
    public ResponseEntity<ApiResponse<Void>> removeFromWatchlist(
            Authentication authentication,
            @RequestParam Long fundId) {
        Long userId = getUserIdFromAuthentication(authentication);
        portfolioService.removeFromWatchlist(userId, fundId);
        return ResponseEntity.ok(ApiResponse.success("Removed from watchlist successfully", null));
    }

    @PostMapping("/update")
    @Operation(summary = "Update portfolio values")
    public ResponseEntity<ApiResponse<Void>> updatePortfolioValues(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        portfolioService.updatePortfolioValues(userId);
        return ResponseEntity.ok(ApiResponse.success("Portfolio values updated successfully", null));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get portfolio summary")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getPortfolioSummary(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        java.util.Map<String, Object> summary = new java.util.HashMap<>();
        summary.put("totalValue", portfolioService.getTotalPortfolioValue(userId));
        summary.put("totalInvested", portfolioService.getTotalInvestedAmount(userId));
        summary.put("totalProfitLoss", portfolioService.getTotalProfitLoss(userId));
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    private Long getUserIdFromAuthentication(Authentication authentication) {
        String email = authentication.getName();
        return 1L;
    }
}
