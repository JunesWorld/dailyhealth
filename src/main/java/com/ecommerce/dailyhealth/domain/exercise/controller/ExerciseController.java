package com.ecommerce.dailyhealth.domain.exercise.controller;

import com.ecommerce.dailyhealth.domain.exercise.dto.ExerciseRequest;
import com.ecommerce.dailyhealth.domain.exercise.dto.ExerciseResponse;
import com.ecommerce.dailyhealth.domain.exercise.service.ExerciseService;
import com.ecommerce.dailyhealth.global.common.enums.MuscleGroup;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;

    @PostMapping
    public ResponseEntity<ExerciseResponse.Item> create(@Valid @RequestBody ExerciseRequest.Create request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ExerciseResponse.ByMuscleGroup>> getAll(@RequestParam Long userId) {
        return ResponseEntity.ok(exerciseService.getAll(userId));
    }

    @GetMapping("/muscle-group/{muscleGroup}")
    public ResponseEntity<List<ExerciseResponse.Item>> getByMuscleGroup(
            @RequestParam Long userId,
            @PathVariable MuscleGroup muscleGroup) {
        return ResponseEntity.ok(exerciseService.getByMuscleGroup(userId, muscleGroup));
    }

    @GetMapping("/names")
    public ResponseEntity<List<String>> getAllNames(@RequestParam Long userId) {
        return ResponseEntity.ok(exerciseService.getAllNames(userId));
    }

    @PatchMapping("/{exerciseId}/name")
    public ResponseEntity<ExerciseResponse.Item> updateName(
            @PathVariable Long exerciseId,
            @Valid @RequestBody ExerciseRequest.UpdateName request) {
        return ResponseEntity.ok(exerciseService.updateName(exerciseId, request));
    }

    @DeleteMapping("/{exerciseId}")
    public ResponseEntity<Void> delete(@PathVariable Long exerciseId) {
        exerciseService.delete(exerciseId);
        return ResponseEntity.noContent().build();
    }
}
