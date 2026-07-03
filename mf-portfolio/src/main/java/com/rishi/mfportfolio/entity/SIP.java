package com.rishi.mfportfolio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sips", indexes = {
    @Index(name = "idx_sips_user", columnList = "user_id"),
    @Index(name = "idx_sips_fund", columnList = "fund_id"),
    @Index(name = "idx_sips_status", columnList = "status")
})
public class SIP extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private Fund fund;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 20)
    private SIPFrequency frequency;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "sip_day")
    private Integer sipDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SIPStatus status = SIPStatus.ACTIVE;

    @Column(name = "total_invested", precision = 19, scale = 2)
    private BigDecimal totalInvested = BigDecimal.ZERO;

    @Column(name = "total_units", precision = 19, scale = 4)
    private BigDecimal totalUnits = BigDecimal.ZERO;

    @Column(name = "next_installment_date")
    private LocalDate nextInstallmentDate;

    @Column(name = "installments_completed")
    private Integer installmentsCompleted = 0;

    @Column(name = "auto_debit", nullable = false)
    private Boolean autoDebit = false;

    @Column(length = 500)
    private String notes;

    public enum SIPFrequency {
        DAILY, WEEKLY, MONTHLY, QUARTERLY
    }

    public enum SIPStatus {
        ACTIVE, PAUSED, COMPLETED, CANCELLED
    }
}
