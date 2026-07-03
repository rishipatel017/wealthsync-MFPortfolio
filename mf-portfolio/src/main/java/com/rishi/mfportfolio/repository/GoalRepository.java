package com.rishi.mfportfolio.repository;

import com.rishi.mfportfolio.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {

    List<Goal> findByUserId(Long userId);

    List<Goal> findByUserIdAndStatus(Long userId, Goal.GoalStatus status);

    @Query("SELECT g FROM Goal g WHERE g.user.id = :userId AND g.isDeleted = false AND g.targetDate <= :date")
    List<Goal> findGoalsDueByDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT g FROM Goal g WHERE g.user.id = :userId AND g.isDeleted = false AND g.status = 'IN_PROGRESS' " +
           "AND g.currentAmount >= g.targetAmount")
    List<Goal> findAchievedGoals(@Param("userId") Long userId);

    @Query("SELECT COUNT(g) FROM Goal g WHERE g.user.id = :userId AND g.isDeleted = false AND g.status = 'IN_PROGRESS'")
    Long countInProgressGoalsByUserId(@Param("userId") Long userId);
}
