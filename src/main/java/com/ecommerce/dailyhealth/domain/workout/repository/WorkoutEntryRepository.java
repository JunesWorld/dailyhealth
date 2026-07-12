package com.ecommerce.dailyhealth.domain.workout.repository;

import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutEntryRepository extends JpaRepository<WorkoutEntry, Long> {

    List<WorkoutEntry> findByWorkoutLogIdOrderBySortOrderAsc(Long workoutLogId);

    void deleteByWorkoutLogId(Long workoutLogId);
}
