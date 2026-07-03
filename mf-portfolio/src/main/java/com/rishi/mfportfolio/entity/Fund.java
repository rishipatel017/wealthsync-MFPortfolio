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
@Table(name = "funds", indexes = {
    @Index(name = "idx_funds_scheme_code", columnList = "scheme_code", unique = true),
    @Index(name = "idx_funds_name", columnList = "name"),
    @Index(name = "idx_funds_category", columnList = "category"),
    @Index(name = "idx_funds_amc", columnList = "amc")
})
public class Fund extends BaseEntity {

    @Column(name = "scheme_code", unique = true, nullable = false, length = 50)
    private String schemeCode;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String schemeName;

    @Column(length = 100)
    private String category;

    @Column(length = 100)
    private String subCategory;

    @Column(length = 100)
    private String amc;

    @Column(precision = 19, scale = 4)
    private BigDecimal nav;

    @Column(name = "nav_date")
    private LocalDate navDate;

    @Column(precision = 5, scale = 2)
    private BigDecimal expenseRatio;

    @Column(precision = 5, scale = 2)
    private BigDecimal exitLoad;

    @Column(name = "exit_load_days")
    private Integer exitLoadDays;

    @Column(name = "min_investment", precision = 19, scale = 2)
    private BigDecimal minInvestment;

    @Column(name = "min_sip", precision = 19, scale = 2)
    private BigDecimal minSip;

    @Column(name = "sip_frequency", length = 20)
    private String sipFrequency;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "fund_type", length = 50)
    private String fundType;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(length = 500)
    private String description;

    @Column(name = "launch_date")
    private LocalDate launchDate;

    @Column(name = "aum", precision = 19, scale = 2)
    private BigDecimal aum;

    @Column(name = "returns_1y", precision = 5, scale = 2)
    private BigDecimal returns1y;

    @Column(name = "returns_3y", precision = 5, scale = 2)
    private BigDecimal returns3y;

    @Column(name = "returns_5y", precision = 5, scale = 2)
    private BigDecimal returns5y;

    @Column(name = "benchmark", length = 100)
    private String benchmark;
}
