package com.ecommerce.dailyhealth.domain.workout.repository;

import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutLog;
import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import com.ecommerce.dailyhealth.global.common.enums.WorkoutLogStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {

    Optional<WorkoutLog> findByUserIdAndLogDate(Long userId, LocalDate logDate);

    List<WorkoutLog> findByUserIdAndLogDateBetween(Long userId, LocalDate from, LocalDate to);

    List<WorkoutLog> findByUserIdAndLogDateBetweenAndStatus(Long userId, LocalDate from, LocalDate to, WorkoutLogStatus status);

    @Query("""
            SELECT DISTINCT wl FROM WorkoutLog wl
            JOIN WorkoutEntry we ON we.workoutLog = wl
            WHERE wl.userId = :userId
              AND wl.logDate BETWEEN :from AND :to
              AND wl.status = :status
              AND we.category = :category
            """)
    List<WorkoutLog> findByUserIdAndLogDateBetweenAndCategoryAndStatus(@Param("userId") Long userId,
                                                               @Param("from") LocalDate from,
                                                               @Param("to") LocalDate to,
                                                               @Param("category") ExerciseCategory category,
                                                               @Param("status") WorkoutLogStatus status);
}
