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
@Table(name = "nav_history", indexes = {
    @Index(name = "idx_nav_history_fund", columnList = "fund_id"),
    @Index(name = "idx_nav_history_date", columnList = "nav_date")
})
public class NavHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private Fund fund;

    @Column(name = "nav_date", nullable = false)
    private LocalDate navDate;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal nav;

    @Column(name = "previous_nav", precision = 19, scale = 4)
    private BigDecimal previousNav;

    @Column(precision = 5, scale = 2)
    private BigDecimal changePercentage;
}
