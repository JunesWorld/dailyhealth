package com.ecommerce.dailyhealth.domain.stats.dto;

import java.time.LocalDate;
import java.util.List;

public class StatsResponse {

    public record FrequencyChart(
            String range,
            List<FrequencyPoint> points
    ) {}

    public record FrequencyPoint(
            String label,
            int count
    ) {}

    public record ExerciseChart(
            String exerciseName,
            List<ExercisePoint> volumePoints,
            List<ExercisePoint> oneRmPoints
    ) {}

    public record ExercisePoint(
            LocalDate date,
            double value
    ) {}
}
