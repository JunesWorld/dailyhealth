package com.ecommerce.dailyhealth.domain.exercise.dto;

import com.ecommerce.dailyhealth.global.common.enums.MuscleGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ExerciseRequest {

    public record Create(
            @NotNull Long userId,
            @NotBlank String name,
            @NotNull MuscleGroup muscleGroup
    ) {}

    public record UpdateName(
            @NotBlank String name
    ) {}
}
