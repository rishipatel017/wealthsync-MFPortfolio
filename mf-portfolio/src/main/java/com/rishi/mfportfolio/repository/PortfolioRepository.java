package com.rishi.mfportfolio.repository;

import com.rishi.mfportfolio.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    List<Portfolio> findByUserId(Long userId);

    List<Portfolio> findByUserIdAndIsDeletedFalse(Long userId);

    Optional<Portfolio> findByUserIdAndFundId(Long userId, Long fundId);

    @Query("SELECT p FROM Portfolio p WHERE p.user.id = :userId AND p.isDeleted = false AND p.isWatchlist = true")
    List<Portfolio> findWatchlistByUserId(@Param("userId") Long userId);

    @Query("SELECT SUM(p.currentValue) FROM Portfolio p WHERE p.user.id = :userId AND p.isDeleted = false")
    Double getTotalPortfolioValue(@Param("userId") Long userId);

    @Query("SELECT SUM(p.investedAmount) FROM Portfolio p WHERE p.user.id = :userId AND p.isDeleted = false")
    Double getTotalInvestedAmount(@Param("userId") Long userId);

    @Query("SELECT SUM(p.profitLoss) FROM Portfolio p WHERE p.user.id = :userId AND p.isDeleted = false")
    Double getTotalProfitLoss(@Param("userId") Long userId);

    void deleteByUserIdAndFundId(Long userId, Long fundId);
}
