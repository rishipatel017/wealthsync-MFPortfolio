package com.rishi.mfportfolio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "goals", indexes = {
    @Index(name = "idx_goals_user", columnList = "user_id"),
    @Index(name = "idx_goals_status", columnList = "status")
})
public class Goal extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal targetAmount;

    @Column(name = "current_amount", precision = 19, scale = 2)
    private BigDecimal currentAmount = BigDecimal.ZERO;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GoalType goalType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GoalStatus status = GoalStatus.IN_PROGRESS;

    @Column(precision = 5, scale = 2)
    private BigDecimal expectedReturn;

    @Column(name = "monthly_contribution", precision = 19, scale = 2)
    private BigDecimal monthlyContribution;

    @Column(name = "is_achieved", nullable = false)
    private Boolean isAchieved = false;

    @Column(name = "achieved_date")
    private LocalDate achievedDate;

    @Column(length = 100)
    private String icon;

    @Column(length = 20)
    private String color;

    public enum GoalType {
        RETIREMENT, EDUCATION, HOME, VACATION, EMERGENCY_FUND, WEALTH_CREATION, TAX_SAVING, OTHER
    }

    public enum GoalStatus {
        IN_PROGRESS, ACHIEVED, DELAYED, CANCELLED
    }
}
