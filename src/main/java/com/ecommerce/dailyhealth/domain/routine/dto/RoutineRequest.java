package com.ecommerce.dailyhealth.domain.routine.dto;

import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class RoutineRequest {

    public record Create(
            @NotNull Long userId,
            @NotBlank String name,
            @NotNull List<EntryItem> entries
    ) {}

    public record SaveFromLog(
            @NotBlank String name
    ) {}

    public record Update(
            @NotBlank String name,
            @NotNull List<EntryItem> entries
    ) {}

    public record EntryItem(
            @NotBlank String exerciseName,
            @NotNull ExerciseCategory category,
            @Min(0) int sortOrder,
            @Min(0) int defaultRestSeconds,
            @NotNull List<SetItem> sets
    ) {}

    public record SetItem(
            @Min(1) int setNumber,
            @NotNull @Min(0) BigDecimal defaultWeightKg,
            @Min(1) int defaultReps
    ) {}
}
