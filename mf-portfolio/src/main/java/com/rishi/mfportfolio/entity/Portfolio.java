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
@Table(name = "portfolios", indexes = {
    @Index(name = "idx_portfolios_user", columnList = "user_id"),
    @Index(name = "idx_portfolios_fund", columnList = "fund_id")
})
public class Portfolio extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private Fund fund;

    @Column(name = "units_held", precision = 19, scale = 4, nullable = false)
    private BigDecimal unitsHeld;

    @Column(name = "average_cost", precision = 19, scale = 4, nullable = false)
    private BigDecimal averageCost;

    @Column(name = "current_value", precision = 19, scale = 2)
    private BigDecimal currentValue;

    @Column(name = "invested_amount", precision = 19, scale = 2)
    private BigDecimal investedAmount;

    @Column(name = "profit_loss", precision = 19, scale = 2)
    private BigDecimal profitLoss;

    @Column(name = "profit_loss_percentage", precision = 5, scale = 2)
    private BigDecimal profitLossPercentage;

    @Column(name = "last_updated")
    private LocalDate lastUpdated;

    @Column(name = "is_watchlist", nullable = false)
    private Boolean isWatchlist = false;
}
