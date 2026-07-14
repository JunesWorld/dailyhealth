package com.ecommerce.dailyhealth.domain.workout.repository;

import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutSet;
import com.ecommerce.dailyhealth.global.common.enums.WorkoutLogStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkoutSetRepository extends JpaRepository<WorkoutSet, Long> {

    List<WorkoutSet> findByWorkoutEntryIdOrderBySetNumberAsc(Long workoutEntryId);

    void deleteByWorkoutEntryId(Long workoutEntryId);

    @Query("""
            SELECT ws FROM WorkoutSet ws
            JOIN ws.workoutEntry we
            JOIN we.workoutLog wl
            WHERE wl.userId = :userId
              AND we.exerciseName = :exerciseName
              AND wl.status = :status
              AND ws.isCompleted = true
            ORDER BY wl.logDate ASC
            """)
    List<WorkoutSet> findByUserIdAndExerciseName(@Param("userId") Long userId,
                                                  @Param("exerciseName") String exerciseName,
                                                  @Param("status") WorkoutLogStatus status);

    @Query("""
            SELECT ws FROM WorkoutSet ws
            JOIN ws.workoutEntry we
            JOIN we.workoutLog wl
            WHERE wl.userId = :userId
              AND we.exerciseName = :exerciseName
              AND ws.isPersonalRecord = true
            """)
    List<WorkoutSet> findPersonalRecordsByUserIdAndExerciseName(@Param("userId") Long userId,
                                                                 @Param("exerciseName") String exerciseName);
}
