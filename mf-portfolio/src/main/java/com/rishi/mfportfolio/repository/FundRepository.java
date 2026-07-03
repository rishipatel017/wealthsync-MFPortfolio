package com.rishi.mfportfolio.repository;

import com.rishi.mfportfolio.entity.Fund;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FundRepository extends JpaRepository<Fund, Long> {

    Optional<Fund> findBySchemeCode(String schemeCode);

    List<Fund> findByCategory(String category);

    List<Fund> findByAmc(String amc);

    List<Fund> findByIsActiveTrue();

    @Query("SELECT f FROM Fund f WHERE f.isDeleted = false AND f.isActive = true AND " +
           "(LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(f.schemeName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(f.schemeCode) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Fund> searchFunds(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT f FROM Fund f WHERE f.isDeleted = false AND f.isActive = true AND " +
           "f.category = :category")
    Page<Fund> findByCategoryAndActive(@Param("category") String category, Pageable pageable);

    @Query("SELECT f FROM Fund f WHERE f.isDeleted = false AND f.isActive = true AND " +
           "f.riskLevel = :riskLevel")
    Page<Fund> findByRiskLevelAndActive(@Param("riskLevel") String riskLevel, Pageable pageable);

    @Query("SELECT f FROM Fund f WHERE f.isDeleted = false AND f.isActive = true AND " +
           "f.fundType = :fundType")
    Page<Fund> findByFundTypeAndActive(@Param("fundType") String fundType, Pageable pageable);
}
