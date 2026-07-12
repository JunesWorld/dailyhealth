package com.ecommerce.dailyhealth.domain.exercise.service;

import com.ecommerce.dailyhealth.domain.exercise.dto.ExerciseRequest;
import com.ecommerce.dailyhealth.domain.exercise.dto.ExerciseResponse;
import com.ecommerce.dailyhealth.domain.exercise.entity.Exercise;
import com.ecommerce.dailyhealth.domain.exercise.repository.ExerciseRepository;
import com.ecommerce.dailyhealth.global.common.enums.MuscleGroup;
import com.ecommerce.dailyhealth.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    @Transactional
    public ExerciseResponse.Item create(ExerciseRequest.Create request) {
        if (exerciseRepository.existsByUserIdAndName(request.userId(), request.name())) {
            throw BusinessException.conflict("이미 등록된 운동명입니다.");
        }
        Exercise exercise = Exercise.builder()
                .userId(request.userId())
                .name(request.name())
                .muscleGroup(request.muscleGroup())
                .build();
        return ExerciseResponse.Item.from(exerciseRepository.save(exercise));
    }

    @Transactional(readOnly = true)
    public List<ExerciseResponse.ByMuscleGroup> getAll(Long userId) {
        return ExerciseResponse.groupByMuscle(
                exerciseRepository.findByUserIdOrderByNameAsc(userId));
    }

    @Transactional(readOnly = true)
    public List<ExerciseResponse.Item> getByMuscleGroup(Long userId, MuscleGroup muscleGroup) {
        return exerciseRepository.findByUserIdAndMuscleGroupOrderByNameAsc(userId, muscleGroup)
                .stream().map(ExerciseResponse.Item::from).toList();
    }

    @Transactional(readOnly = true)
    public List<String> getAllNames(Long userId) {
        return exerciseRepository.findByUserIdOrderByNameAsc(userId)
                .stream().map(Exercise::getName).toList();
    }

    @Transactional
    public ExerciseResponse.Item updateName(Long exerciseId, ExerciseRequest.UpdateName request) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> BusinessException.notFound("운동을 찾을 수 없습니다."));
        if (exerciseRepository.existsByUserIdAndName(exercise.getUserId(), request.name())) {
            throw BusinessException.conflict("이미 등록된 운동명입니다.");
        }
        exercise.updateName(request.name());
        return ExerciseResponse.Item.from(exercise);
    }

    @Transactional
    public void delete(Long exerciseId) {
        exerciseRepository.deleteById(exerciseId);
    }
}
