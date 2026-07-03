package com.rishi.mfportfolio.service;

import com.rishi.mfportfolio.entity.Fund;
import com.rishi.mfportfolio.entity.Portfolio;
import com.rishi.mfportfolio.entity.User;
import com.rishi.mfportfolio.repository.FundRepository;
import com.rishi.mfportfolio.repository.PortfolioRepository;
import com.rishi.mfportfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;
    private final FundRepository fundRepository;

    public List<Portfolio> getUserPortfolio(Long userId) {
        return portfolioRepository.findByUserIdAndIsDeletedFalse(userId);
    }

    public Portfolio getUserPortfolioByFund(Long userId, Long fundId) {
        return portfolioRepository.findByUserIdAndFundId(userId, fundId)
                .orElse(null);
    }

    public List<Portfolio> getUserWatchlist(Long userId) {
        return portfolioRepository.findWatchlistByUserId(userId);
    }

    @Transactional
    public Portfolio addToPortfolio(Long userId, Long fundId, BigDecimal units, BigDecimal nav) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Fund fund = fundRepository.findById(fundId)
                .orElseThrow(() -> new RuntimeException("Fund not found"));

        Portfolio portfolio = portfolioRepository.findByUserIdAndFundId(userId, fundId)
                .orElse(new Portfolio());

        if (portfolio.getId() == null) {
            portfolio.setUser(user);
            portfolio.setFund(fund);
            portfolio.setUnitsHeld(units);
            portfolio.setAverageCost(nav);
            portfolio.setInvestedAmount(nav.multiply(units));
        } else {
            BigDecimal totalUnits = portfolio.getUnitsHeld().add(units);
            BigDecimal totalInvested = portfolio.getInvestedAmount().add(nav.multiply(units));
            portfolio.setUnitsHeld(totalUnits);
            portfolio.setAverageCost(totalInvested.divide(totalUnits, 4, java.math.RoundingMode.HALF_UP));
            portfolio.setInvestedAmount(totalInvested);
        }

        portfolio.setCurrentValue(fund.getNav().multiply(portfolio.getUnitsHeld()));
        portfolio.setProfitLoss(portfolio.getCurrentValue().subtract(portfolio.getInvestedAmount()));
        portfolio.setProfitLossPercentage(
                portfolio.getInvestedAmount().compareTo(BigDecimal.ZERO) > 0
                        ? portfolio.getProfitLoss().divide(portfolio.getInvestedAmount(), 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                        : BigDecimal.ZERO
        );
        portfolio.setLastUpdated(LocalDate.now());
        portfolio.setIsWatchlist(false);

        return portfolioRepository.save(portfolio);
    }

    @Transactional
    public Portfolio removeFromPortfolio(Long userId, Long fundId, BigDecimal units) {
        Portfolio portfolio = portfolioRepository.findByUserIdAndFundId(userId, fundId)
                .orElseThrow(() -> new RuntimeException("Portfolio entry not found"));

        if (portfolio.getUnitsHeld().compareTo(units) < 0) {
            throw new RuntimeException("Insufficient units to redeem");
        }

        BigDecimal remainingUnits = portfolio.getUnitsHeld().subtract(units);
        BigDecimal redeemedAmount = portfolio.getAverageCost().multiply(units);

        if (remainingUnits.compareTo(BigDecimal.ZERO) == 0) {
            portfolio.setIsDeleted(true);
        } else {
            portfolio.setUnitsHeld(remainingUnits);
            portfolio.setInvestedAmount(portfolio.getInvestedAmount().subtract(redeemedAmount));
            portfolio.setCurrentValue(portfolio.getFund().getNav().multiply(remainingUnits));
            portfolio.setProfitLoss(portfolio.getCurrentValue().subtract(portfolio.getInvestedAmount()));
            portfolio.setProfitLossPercentage(
                    portfolio.getInvestedAmount().compareTo(BigDecimal.ZERO) > 0
                            ? portfolio.getProfitLoss().divide(portfolio.getInvestedAmount(), 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                            : BigDecimal.ZERO
            );
        }

        return portfolioRepository.save(portfolio);
    }

    @Transactional
    public Portfolio addToWatchlist(Long userId, Long fundId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Fund fund = fundRepository.findById(fundId)
                .orElseThrow(() -> new RuntimeException("Fund not found"));

        Portfolio portfolio = portfolioRepository.findByUserIdAndFundId(userId, fundId)
                .orElse(new Portfolio());

        portfolio.setUser(user);
        portfolio.setFund(fund);
        portfolio.setUnitsHeld(BigDecimal.ZERO);
        portfolio.setAverageCost(BigDecimal.ZERO);
        portfolio.setInvestedAmount(BigDecimal.ZERO);
        portfolio.setCurrentValue(BigDecimal.ZERO);
        portfolio.setProfitLoss(BigDecimal.ZERO);
        portfolio.setProfitLossPercentage(BigDecimal.ZERO);
        portfolio.setIsWatchlist(true);
        portfolio.setLastUpdated(LocalDate.now());

        return portfolioRepository.save(portfolio);
    }

    @Transactional
    public void removeFromWatchlist(Long userId, Long fundId) {
        Portfolio portfolio = portfolioRepository.findByUserIdAndFundId(userId, fundId)
                .orElseThrow(() -> new RuntimeException("Watchlist entry not found"));

        if (portfolio.getUnitsHeld().compareTo(BigDecimal.ZERO) == 0) {
            portfolioRepository.delete(portfolio);
        } else {
            portfolio.setIsWatchlist(false);
            portfolioRepository.save(portfolio);
        }
    }

    @Transactional
    public void updatePortfolioValues(Long userId) {
        List<Portfolio> portfolios = portfolioRepository.findByUserIdAndIsDeletedFalse(userId);
        for (Portfolio portfolio : portfolios) {
            Fund fund = portfolio.getFund();
            portfolio.setCurrentValue(fund.getNav().multiply(portfolio.getUnitsHeld()));
            portfolio.setProfitLoss(portfolio.getCurrentValue().subtract(portfolio.getInvestedAmount()));
            portfolio.setProfitLossPercentage(
                    portfolio.getInvestedAmount().compareTo(BigDecimal.ZERO) > 0
                            ? portfolio.getProfitLoss().divide(portfolio.getInvestedAmount(), 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                            : BigDecimal.ZERO
            );
            portfolio.setLastUpdated(LocalDate.now());
            portfolioRepository.save(portfolio);
        }
    }

    public Double getTotalPortfolioValue(Long userId) {
        return portfolioRepository.getTotalPortfolioValue(userId);
    }

    public Double getTotalInvestedAmount(Long userId) {
        return portfolioRepository.getTotalInvestedAmount(userId);
    }

    public Double getTotalProfitLoss(Long userId) {
        return portfolioRepository.getTotalProfitLoss(userId);
    }
}
