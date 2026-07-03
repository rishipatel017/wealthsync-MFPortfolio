package com.rishi.mfportfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private BigDecimal totalPortfolioValue;
    private BigDecimal totalInvestedAmount;
    private BigDecimal totalProfitLoss;
    private BigDecimal totalProfitLossPercentage;
    private Long activeSIPs;
    private BigDecimal monthlySIPAmount;
    private Long inProgressGoals;
    private List<PortfolioResponse> topHoldings;
}
