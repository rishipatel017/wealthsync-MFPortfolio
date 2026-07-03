package com.rishi.mfportfolio.repository;

import com.rishi.mfportfolio.entity.NavHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface NavHistoryRepository extends JpaRepository<NavHistory, Long> {

    List<NavHistory> findByFundId(Long fundId);

    List<NavHistory> findByFundIdOrderByNavDateDesc(Long fundId);

    Optional<NavHistory> findByFundIdAndNavDate(Long fundId, LocalDate navDate);

    @Query("SELECT n FROM NavHistory n WHERE n.fund.id = :fundId AND n.isDeleted = false " +
           "ORDER BY n.navDate DESC")
    Page<NavHistory> findByFundIdPaged(@Param("fundId") Long fundId, Pageable pageable);

    @Query("SELECT n FROM NavHistory n WHERE n.fund.id = :fundId AND n.isDeleted = false " +
           "AND n.navDate BETWEEN :startDate AND :endDate ORDER BY n.navDate ASC")
    List<NavHistory> findByFundIdAndDateRange(@Param("fundId") Long fundId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    @Query("SELECT n FROM NavHistory n WHERE n.fund.id = :fundId AND n.isDeleted = false " +
           "ORDER BY n.navDate DESC")
    List<NavHistory> findLatestNavByFundId(@Param("fundId") Long fundId, Pageable pageable);
}
