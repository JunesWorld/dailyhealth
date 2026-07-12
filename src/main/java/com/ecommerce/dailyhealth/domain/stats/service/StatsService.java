package com.ecommerce.dailyhealth.domain.stats.service;

import com.ecommerce.dailyhealth.domain.stats.dto.StatsResponse;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutLog;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutSet;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutLogRepository;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutSetRepository;
import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import com.ecommerce.dailyhealth.global.common.enums.WorkoutLogStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final WorkoutLogRepository workoutLogRepository;
    private final WorkoutSetRepository workoutSetRepository;

    @Transactional(readOnly = true)
    public StatsResponse.FrequencyChart getFrequency(Long userId, String range,
                                                      Optional<ExerciseCategory> category) {
        LocalDate from = switch (range) {
            case "WEEK"  -> LocalDate.now().minusWeeks(1);
            case "MONTH" -> LocalDate.now().minusMonths(1);
            case "YEAR"  -> LocalDate.now().minusYears(1);
            default -> throw new IllegalArgumentException("지원하지 않는 범위입니다: " + range);
        };

        List<WorkoutLog> logs = category
                .map(cat -> workoutLogRepository.findByUserIdAndLogDateBetweenAndCategoryAndStatus(
                        userId, from, LocalDate.now(), cat, WorkoutLogStatus.COMPLETED))
                .orElseGet(() -> workoutLogRepository.findByUserIdAndLogDateBetweenAndStatus(
                        userId, from, LocalDate.now(), WorkoutLogStatus.COMPLETED));

        DateTimeFormatter formatter = switch (range) {
            case "WEEK", "MONTH" -> DateTimeFormatter.ofPattern("MM/dd");
            default              -> DateTimeFormatter.ofPattern("yyyy/MM");
        };

        Map<String, Long> countByLabel = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getLogDate().format(formatter),
                        Collectors.counting()
                ));

        List<StatsResponse.FrequencyPoint> points = countByLabel.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new StatsResponse.FrequencyPoint(e.getKey(), e.getValue().intValue()))
                .toList();

        return new StatsResponse.FrequencyChart(range, points);
    }

    @Transactional(readOnly = true)
    public StatsResponse.ExerciseChart getExerciseChart(Long userId, String exerciseName) {
        List<WorkoutSet> sets = workoutSetRepository.findByUserIdAndExerciseName(userId, exerciseName, WorkoutLogStatus.COMPLETED);

        Map<LocalDate, List<WorkoutSet>> byDate = sets.stream()
                .collect(Collectors.groupingBy(
                        ws -> ws.getWorkoutEntry().getWorkoutLog().getLogDate()
                ));

        List<StatsResponse.ExercisePoint> volumePoints = byDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new StatsResponse.ExercisePoint(
                        e.getKey(),
                        e.getValue().stream().mapToLong(WorkoutSet::volume).sum()
                ))
                .toList();

        List<StatsResponse.ExercisePoint> oneRmPoints = byDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new StatsResponse.ExercisePoint(
                        e.getKey(),
                        e.getValue().stream()
                                .mapToDouble(WorkoutSet::estimatedOneRepMax)
                                .max().orElse(0)
                ))
                .toList();

        return new StatsResponse.ExerciseChart(exerciseName, volumePoints, oneRmPoints);
    }
}
