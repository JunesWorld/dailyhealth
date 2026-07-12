package com.ecommerce.dailyhealth.domain.exercise.repository;

import com.ecommerce.dailyhealth.domain.exercise.entity.Exercise;
import com.ecommerce.dailyhealth.global.common.enums.MuscleGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    List<Exercise> findByUserIdOrderByNameAsc(Long userId);

    List<Exercise> findByUserIdAndMuscleGroupOrderByNameAsc(Long userId, MuscleGroup muscleGroup);

    boolean existsByUserIdAndName(Long userId, String name);
}
