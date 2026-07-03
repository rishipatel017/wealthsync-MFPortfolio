package com.rishi.mfportfolio.service;

import com.rishi.mfportfolio.entity.Goal;
import com.rishi.mfportfolio.entity.User;
import com.rishi.mfportfolio.repository.GoalRepository;
import com.rishi.mfportfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public List<Goal> getUserGoals(Long userId) {
        return goalRepository.findByUserId(userId);
    }

    public List<Goal> getUserGoalsByStatus(Long userId, Goal.GoalStatus status) {
        return goalRepository.findByUserIdAndStatus(userId, status);
    }

    public Goal getGoalById(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));
    }

    @Transactional
    public Goal createGoal(Long userId, String name, String description, BigDecimal targetAmount,
                          LocalDate targetDate, Goal.GoalType goalType, BigDecimal expectedReturn,
                          BigDecimal monthlyContribution, String icon, String color) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Goal goal = new Goal();
        goal.setUser(user);
        goal.setName(name);
        goal.setDescription(description);
        goal.setTargetAmount(targetAmount);
        goal.setCurrentAmount(BigDecimal.ZERO);
        goal.setTargetDate(targetDate);
        goal.setGoalType(goalType);
        goal.setStatus(Goal.GoalStatus.IN_PROGRESS);
        goal.setExpectedReturn(expectedReturn);
        goal.setMonthlyContribution(monthlyContribution);
        goal.setIsAchieved(false);
        goal.setIcon(icon);
        goal.setColor(color);

        return goalRepository.save(goal);
    }

    @Transactional
    public Goal updateGoal(Long id, Goal goalDetails) {
        Goal goal = getGoalById(id);

        goal.setName(goalDetails.getName());
        goal.setDescription(goalDetails.getDescription());
        goal.setTargetAmount(goalDetails.getTargetAmount());
        goal.setTargetDate(goalDetails.getTargetDate());
        goal.setExpectedReturn(goalDetails.getExpectedReturn());
        goal.setMonthlyContribution(goalDetails.getMonthlyContribution());
        goal.setIcon(goalDetails.getIcon());
        goal.setColor(goalDetails.getColor());

        return goalRepository.save(goal);
    }

    @Transactional
    public Goal updateGoalProgress(Long id, BigDecimal amount) {
        Goal goal = getGoalById(id);
        goal.setCurrentAmount(goal.getCurrentAmount().add(amount));

        if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(Goal.GoalStatus.ACHIEVED);
            goal.setIsAchieved(true);
            goal.setAchievedDate(LocalDate.now());
        }

        return goalRepository.save(goal);
    }

    @Transactional
    public void deleteGoal(Long id) {
        Goal goal = getGoalById(id);
        goal.setIsDeleted(true);
        goalRepository.save(goal);
    }

    public BigDecimal calculateRequiredMonthlyContribution(Long goalId) {
        Goal goal = getGoalById(goalId);
        BigDecimal remainingAmount = goal.getTargetAmount().subtract(goal.getCurrentAmount());
        long monthsRemaining = java.time.temporal.ChronoUnit.MONTHS.between(LocalDate.now(), goal.getTargetDate());

        if (monthsRemaining <= 0) {
            return remainingAmount;
        }

        BigDecimal monthlyRate = goal.getExpectedReturn()
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return remainingAmount.divide(BigDecimal.valueOf(monthsRemaining), 2, RoundingMode.HALF_UP);
        }

        BigDecimal factor = BigDecimal.ONE.add(monthlyRate).pow((int) monthsRemaining);
        BigDecimal numerator = remainingAmount.multiply(monthlyRate).multiply(factor);
        BigDecimal denominator = factor.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    public List<Goal> getGoalsDueSoon(Long userId, int days) {
        LocalDate dueDate = LocalDate.now().plusDays(days);
        return goalRepository.findGoalsDueByDate(userId, dueDate);
    }

    @Transactional
    public void checkAndMarkAchievedGoals(Long userId) {
        List<Goal> achievedGoals = goalRepository.findAchievedGoals(userId);
        for (Goal goal : achievedGoals) {
            goal.setStatus(Goal.GoalStatus.ACHIEVED);
            goal.setIsAchieved(true);
            goal.setAchievedDate(LocalDate.now());
            goalRepository.save(goal);
        }
    }

    public Long countInProgressGoals(Long userId) {
        return goalRepository.countInProgressGoalsByUserId(userId);
    }

    public BigDecimal getTotalTargetAmount(Long userId) {
        return goalRepository.findByUserId(userId).stream()
                .map(Goal::getTargetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalCurrentAmount(Long userId) {
        return goalRepository.findByUserId(userId).stream()
                .map(Goal::getCurrentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
