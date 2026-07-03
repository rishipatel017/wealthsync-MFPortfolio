package com.rishi.mfportfolio.controller;

import com.rishi.mfportfolio.dto.ApiResponse;
import com.rishi.mfportfolio.entity.Fund;
import com.rishi.mfportfolio.service.FundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/funds")
@RequiredArgsConstructor
@Tag(name = "Funds", description = "Mutual fund endpoints")
public class FundController {

    private final FundService fundService;

    @GetMapping("/{id}")
    @Operation(summary = "Get fund by ID")
    public ResponseEntity<ApiResponse<Fund>> getFundById(@PathVariable Long id) {
        Fund fund = fundService.getFundById(id);
        return ResponseEntity.ok(ApiResponse.success(fund));
    }

    @GetMapping("/scheme/{schemeCode}")
    @Operation(summary = "Get fund by scheme code")
    public ResponseEntity<ApiResponse<Fund>> getFundBySchemeCode(@PathVariable String schemeCode) {
        Fund fund = fundService.getFundBySchemeCode(schemeCode);
        return ResponseEntity.ok(ApiResponse.success(fund));
    }

    @GetMapping("/search")
    @Operation(summary = "Search funds")
    public ResponseEntity<ApiResponse<Page<Fund>>> searchFunds(
            @RequestParam String keyword,
            Pageable pageable) {
        Page<Fund> funds = fundService.searchFunds(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(funds));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get funds by category")
    public ResponseEntity<ApiResponse<Page<Fund>>> getFundsByCategory(
            @PathVariable String category,
            Pageable pageable) {
        Page<Fund> funds = fundService.getFundsByCategory(category, pageable);
        return ResponseEntity.ok(ApiResponse.success(funds));
    }

    @GetMapping("/risk/{riskLevel}")
    @Operation(summary = "Get funds by risk level")
    public ResponseEntity<ApiResponse<Page<Fund>>> getFundsByRiskLevel(
            @PathVariable String riskLevel,
            Pageable pageable) {
        Page<Fund> funds = fundService.getFundsByRiskLevel(riskLevel, pageable);
        return ResponseEntity.ok(ApiResponse.success(funds));
    }

    @GetMapping("/type/{fundType}")
    @Operation(summary = "Get funds by fund type")
    public ResponseEntity<ApiResponse<Page<Fund>>> getFundsByFundType(
            @PathVariable String fundType,
            Pageable pageable) {
        Page<Fund> funds = fundService.getFundsByFundType(fundType, pageable);
        return ResponseEntity.ok(ApiResponse.success(funds));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active funds")
    public ResponseEntity<ApiResponse<java.util.List<Fund>>> getAllActiveFunds() {
        java.util.List<Fund> funds = fundService.getAllActiveFunds();
        return ResponseEntity.ok(ApiResponse.success(funds));
    }

    @PostMapping
    @Operation(summary = "Create a new fund")
    public ResponseEntity<ApiResponse<Fund>> createFund(@RequestBody Fund fund) {
        Fund createdFund = fundService.createFund(fund);
        return ResponseEntity.ok(ApiResponse.success("Fund created successfully", createdFund));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update fund")
    public ResponseEntity<ApiResponse<Fund>> updateFund(@PathVariable Long id, @RequestBody Fund fund) {
        Fund updatedFund = fundService.updateFund(id, fund);
        return ResponseEntity.ok(ApiResponse.success("Fund updated successfully", updatedFund));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete fund")
    public ResponseEntity<ApiResponse<Void>> deleteFund(@PathVariable Long id) {
        fundService.deleteFund(id);
        return ResponseEntity.ok(ApiResponse.success("Fund deleted successfully", null));
    }
}
