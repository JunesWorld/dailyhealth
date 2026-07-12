package com.ecommerce.dailyhealth.domain.workout.dto;

import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class WorkoutRequest {

    public record StartLog(
            @NotNull Long userId,
            LocalDate logDate
    ) {}

    public record AddEntry(
            @NotBlank String exerciseName,
            @NotNull ExerciseCategory category,
            @Min(0) int sortOrder,
            @Min(0) int restSeconds
    ) {}

    public record UpdateEntryOrder(
            @Min(0) int sortOrder
    ) {}

    public record UpdateEntry(
            @NotBlank String exerciseName,
            @Min(0) int restSeconds
    ) {}

    public record AddSet(
            @Min(1) int setNumber,
            @NotNull @Min(0) BigDecimal weightKg,
            @Min(1) int reps
    ) {}

    public record UpdateSet(
            @NotNull @Min(0) BigDecimal weightKg,
            @Min(1) int reps,
            boolean isCompleted
    ) {}
}
