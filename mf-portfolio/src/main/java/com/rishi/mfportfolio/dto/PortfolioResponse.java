package com.rishi.mfportfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioResponse {

    private Long id;
    private Long fundId;
    private String fundName;
    private String schemeCode;
    private String category;
    private BigDecimal unitsHeld;
    private BigDecimal averageCost;
    private BigDecimal currentValue;
    private BigDecimal investedAmount;
    private BigDecimal profitLoss;
    private BigDecimal profitLossPercentage;
    private LocalDate lastUpdated;
    private Boolean isWatchlist;
}
