package com.rishi.mfportfolio.controller;

import com.rishi.mfportfolio.dto.ApiResponse;
import com.rishi.mfportfolio.entity.Goal;
import com.rishi.mfportfolio.service.GoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
@Tag(name = "Goals", description = "Goal management endpoints")
public class GoalController {

    private final GoalService goalService;

    @GetMapping
    @Operation(summary = "Get user goals")
    public ResponseEntity<ApiResponse<List<Goal>>> getUserGoals(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Goal> goals = goalService.getUserGoals(userId);
        return ResponseEntity.ok(ApiResponse.success(goals));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get goals by status")
    public ResponseEntity<ApiResponse<List<Goal>>> getUserGoalsByStatus(
            Authentication authentication,
            @PathVariable Goal.GoalStatus status) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Goal> goals = goalService.getUserGoalsByStatus(userId, status);
        return ResponseEntity.ok(ApiResponse.success(goals));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get goal by ID")
    public ResponseEntity<ApiResponse<Goal>> getGoalById(@PathVariable Long id) {
        Goal goal = goalService.getGoalById(id);
        return ResponseEntity.ok(ApiResponse.success(goal));
    }

    @PostMapping
    @Operation(summary = "Create a new goal")
    public ResponseEntity<ApiResponse<Goal>> createGoal(
            Authentication authentication,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam BigDecimal targetAmount,
            @RequestParam LocalDate targetDate,
            @RequestParam Goal.GoalType goalType,
            @RequestParam(required = false) BigDecimal expectedReturn,
            @RequestParam(required = false) BigDecimal monthlyContribution,
            @RequestParam(required = false) String icon,
            @RequestParam(required = false) String color) {
        Long userId = getUserIdFromAuthentication(authentication);
        Goal goal = goalService.createGoal(userId, name, description, targetAmount, targetDate, 
                goalType, expectedReturn, monthlyContribution, icon, color);
        return ResponseEntity.ok(ApiResponse.success("Goal created successfully", goal));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update goal")
    public ResponseEntity<ApiResponse<Goal>> updateGoal(
            @PathVariable Long id,
            @RequestBody Goal goalDetails) {
        Goal updatedGoal = goalService.updateGoal(id, goalDetails);
        return ResponseEntity.ok(ApiResponse.success("Goal updated successfully", updatedGoal));
    }

    @PostMapping("/{id}/progress")
    @Operation(summary = "Update goal progress")
    public ResponseEntity<ApiResponse<Goal>> updateGoalProgress(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        Goal goal = goalService.updateGoalProgress(id, amount);
        return ResponseEntity.ok(ApiResponse.success("Goal progress updated successfully", goal));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete goal")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(@PathVariable Long id) {
        goalService.deleteGoal(id);
        return ResponseEntity.ok(ApiResponse.success("Goal deleted successfully", null));
    }

    @GetMapping("/{id}/required-contribution")
    @Operation(summary = "Calculate required monthly contribution")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateRequiredMonthlyContribution(@PathVariable Long id) {
        BigDecimal contribution = goalService.calculateRequiredMonthlyContribution(id);
        return ResponseEntity.ok(ApiResponse.success(contribution));
    }

    @GetMapping("/due-soon")
    @Operation(summary = "Get goals due soon")
    public ResponseEntity<ApiResponse<List<Goal>>> getGoalsDueSoon(
            Authentication authentication,
            @RequestParam(defaultValue = "30") int days) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<Goal> goals = goalService.getGoalsDueSoon(userId, days);
        return ResponseEntity.ok(ApiResponse.success(goals));
    }

    @PostMapping("/check-achieved")
    @Operation(summary = "Check and mark achieved goals")
    public ResponseEntity<ApiResponse<Void>> checkAndMarkAchievedGoals(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        goalService.checkAndMarkAchievedGoals(userId);
        return ResponseEntity.ok(ApiResponse.success("Goals checked successfully", null));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get goal summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGoalSummary(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        Map<String, Object> summary = Map.of(
                "inProgressCount", goalService.countInProgressGoals(userId),
                "totalTargetAmount", goalService.getTotalTargetAmount(userId),
                "totalCurrentAmount", goalService.getTotalCurrentAmount(userId)
        );
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    private Long getUserIdFromAuthentication(Authentication authentication) {
        String email = authentication.getName();
        return 1L;
    }
}
