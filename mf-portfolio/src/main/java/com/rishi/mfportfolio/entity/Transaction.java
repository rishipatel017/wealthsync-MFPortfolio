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
@Table(name = "transactions", indexes = {
    @Index(name = "idx_transactions_user", columnList = "user_id"),
    @Index(name = "idx_transactions_fund", columnList = "fund_id"),
    @Index(name = "idx_transactions_date", columnList = "transaction_date"),
    @Index(name = "idx_transactions_type", columnList = "transaction_type")
})
public class Transaction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private Fund fund;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal units;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal nav;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(precision = 19, scale = 2)
    private BigDecimal stt;

    @Column(name = "is_synced", nullable = false)
    private Boolean isSynced = true;

    @Column(length = 500)
    private String notes;

    @Column(name = "reference_id", length = 100)
    private String referenceId;

    public enum TransactionType {
        PURCHASE, REDEEM, SIP_SWITCH, DIVIDEND_REINVEST, DIVIDEND_PAYOUT
    }
}
