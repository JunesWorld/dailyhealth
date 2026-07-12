package com.ecommerce.dailyhealth.domain.workout.dto;

import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutEntry;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutLog;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutSet;
import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import com.ecommerce.dailyhealth.global.common.enums.VolumeLevel;
import com.ecommerce.dailyhealth.global.common.enums.WorkoutLogStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class WorkoutResponse {

    public record Log(
            Long id,
            LocalDate logDate,
            LocalDateTime startedAt,
            LocalDateTime finishedAt,
            Integer durationSeconds,
            WorkoutLogStatus status,
            Long totalVolume,
            List<Entry> entries
    ) {
        public static Log of(WorkoutLog log, List<Entry> entries) {
            return new Log(
                    log.getId(), log.getLogDate(), log.getStartedAt(),
                    log.getFinishedAt(), log.getDurationSeconds(),
                    log.getStatus(), log.getTotalVolume(), entries
            );
        }
    }

    public record Entry(
            Long id,
            String exerciseName,
            ExerciseCategory category,
            int sortOrder,
            int restSeconds,
            List<Set> sets
    ) {
        public static Entry of(WorkoutEntry entry, List<Set> sets) {
            return new Entry(
                    entry.getId(), entry.getExerciseName(), entry.getCategory(),
                    entry.getSortOrder(), entry.getRestSeconds(), sets
            );
        }
    }

    public record Set(
            Long id,
            int setNumber,
            BigDecimal weightKg,
            int reps,
            boolean isCompleted,
            boolean isPersonalRecord,
            double estimatedOneRepMax
    ) {
        public static Set from(WorkoutSet ws) {
            return new Set(
                    ws.getId(), ws.getSetNumber(), ws.getWeightKg(),
                    ws.getReps(), ws.isCompleted(), ws.isPersonalRecord(),
                    ws.estimatedOneRepMax()
            );
        }
    }

    public record CalendarDay(
            LocalDate date,
            WorkoutLogStatus status,
            VolumeLevel volumeLevel,
            long totalVolume
    ) {}
}
