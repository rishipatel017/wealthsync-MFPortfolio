package com.rishi.mfportfolio.controller;

import com.rishi.mfportfolio.dto.ApiResponse;
import com.rishi.mfportfolio.entity.SIP;
import com.rishi.mfportfolio.service.SIPService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sips")
@RequiredArgsConstructor
@Tag(name = "SIP", description = "SIP management endpoints")
public class SIPController {

    private final SIPService sipService;

    @GetMapping
    @Operation(summary = "Get user SIPs")
    public ResponseEntity<ApiResponse<List<SIP>>> getUserSIPs(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<SIP> sips = sipService.getUserSIPs(userId);
        return ResponseEntity.ok(ApiResponse.success(sips));
    }

    @GetMapping("/active")
    @Operation(summary = "Get user active SIPs")
    public ResponseEntity<ApiResponse<List<SIP>>> getUserActiveSIPs(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<SIP> sips = sipService.getUserActiveSIPs(userId);
        return ResponseEntity.ok(ApiResponse.success(sips));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get SIP by ID")
    public ResponseEntity<ApiResponse<SIP>> getSIPById(@PathVariable Long id) {
        SIP sip = sipService.getSIPById(id);
        return ResponseEntity.ok(ApiResponse.success(sip));
    }

    @PostMapping
    @Operation(summary = "Create a new SIP")
    public ResponseEntity<ApiResponse<SIP>> createSIP(
            Authentication authentication,
            @RequestParam Long fundId,
            @RequestParam String name,
            @RequestParam BigDecimal amount,
            @RequestParam SIP.SIPFrequency frequency,
            @RequestParam LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) Integer sipDay,
            @RequestParam(defaultValue = "false") Boolean autoDebit,
            @RequestParam(required = false) String notes) {
        Long userId = getUserIdFromAuthentication(authentication);
        SIP sip = sipService.createSIP(userId, fundId, name, amount, frequency, startDate, 
                endDate, sipDay, autoDebit, notes);
        return ResponseEntity.ok(ApiResponse.success("SIP created successfully", sip));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update SIP")
    public ResponseEntity<ApiResponse<SIP>> updateSIP(
            @PathVariable Long id,
            @RequestBody SIP sipDetails) {
        SIP updatedSip = sipService.updateSIP(id, sipDetails);
        return ResponseEntity.ok(ApiResponse.success("SIP updated successfully", updatedSip));
    }

    @PostMapping("/{id}/pause")
    @Operation(summary = "Pause SIP")
    public ResponseEntity<ApiResponse<SIP>> pauseSIP(@PathVariable Long id) {
        SIP sip = sipService.pauseSIP(id);
        return ResponseEntity.ok(ApiResponse.success("SIP paused successfully", sip));
    }

    @PostMapping("/{id}/resume")
    @Operation(summary = "Resume SIP")
    public ResponseEntity<ApiResponse<SIP>> resumeSIP(@PathVariable Long id) {
        SIP sip = sipService.resumeSIP(id);
        return ResponseEntity.ok(ApiResponse.success("SIP resumed successfully", sip));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel SIP")
    public ResponseEntity<ApiResponse<Void>> cancelSIP(@PathVariable Long id) {
        sipService.cancelSIP(id);
        return ResponseEntity.ok(ApiResponse.success("SIP cancelled successfully", null));
    }

    @PostMapping("/process")
    @Operation(summary = "Process all pending SIPs")
    public ResponseEntity<ApiResponse<Void>> processAllPendingSIPs() {
        sipService.processAllPendingSIPs();
        return ResponseEntity.ok(ApiResponse.success("SIPs processed successfully", null));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get SIP summary")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getSIPSummary(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        java.util.Map<String, Object> summary = new java.util.HashMap<>();
        summary.put("totalActiveSIPAmount", sipService.getTotalActiveSIPAmount(userId));
        summary.put("activeSIPCount", sipService.countActiveSIPs(userId));
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    private Long getUserIdFromAuthentication(Authentication authentication) {
        String email = authentication.getName();
        return 1L;
    }
}
