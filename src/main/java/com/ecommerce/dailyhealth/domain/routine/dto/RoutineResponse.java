package com.ecommerce.dailyhealth.domain.routine.dto;

import com.ecommerce.dailyhealth.domain.routine.entity.Routine;
import com.ecommerce.dailyhealth.domain.routine.entity.RoutineEntry;
import com.ecommerce.dailyhealth.domain.routine.entity.RoutineSet;
import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;

import java.math.BigDecimal;
import java.util.List;

public class RoutineResponse {

    public record Summary(
            Long id,
            String name
    ) {
        public static Summary from(Routine routine) {
            return new Summary(routine.getId(), routine.getName());
        }
    }

    public record Detail(
            Long id,
            String name,
            List<Entry> entries
    ) {
        public static Detail of(Routine routine, List<Entry> entries) {
            return new Detail(routine.getId(), routine.getName(), entries);
        }
    }

    public record Entry(
            Long id,
            String exerciseName,
            ExerciseCategory category,
            int sortOrder,
            int defaultRestSeconds,
            List<Set> sets
    ) {
        public static Entry of(RoutineEntry entry, List<Set> sets) {
            return new Entry(
                    entry.getId(), entry.getExerciseName(), entry.getCategory(),
                    entry.getSortOrder(), entry.getDefaultRestSeconds(), sets
            );
        }
    }

    public record Set(
            Long id,
            int setNumber,
            BigDecimal defaultWeightKg,
            int defaultReps
    ) {
        public static Set from(RoutineSet rs) {
            return new Set(rs.getId(), rs.getSetNumber(), rs.getDefaultWeightKg(), rs.getDefaultReps());
        }
    }
}
