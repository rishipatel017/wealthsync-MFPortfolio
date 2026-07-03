package com.rishi.mfportfolio.repository;

import com.rishi.mfportfolio.entity.SIP;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SIPRepository extends JpaRepository<SIP, Long> {

    List<SIP> findByUserId(Long userId);

    List<SIP> findByUserIdAndStatus(Long userId, SIP.SIPStatus status);

    Optional<SIP> findByUserIdAndFundId(Long userId, Long fundId);

    @Query("SELECT s FROM SIP s WHERE s.user.id = :userId AND s.isDeleted = false AND s.status = 'ACTIVE' " +
           "AND s.nextInstallmentDate <= :date")
    List<SIP> findPendingSIPs(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT s FROM SIP s WHERE s.status = 'ACTIVE' AND s.nextInstallmentDate <= :date")
    List<SIP> findAllPendingSIPs(@Param("date") LocalDate date);

    @Query("SELECT SUM(s.amount) FROM SIP s WHERE s.user.id = :userId AND s.isDeleted = false AND s.status = 'ACTIVE'")
    Double getTotalActiveSIPAmount(@Param("userId") Long userId);

    @Query("SELECT COUNT(s) FROM SIP s WHERE s.user.id = :userId AND s.isDeleted = false AND s.status = 'ACTIVE'")
    Long countActiveSIPsByUserId(@Param("userId") Long userId);
}
