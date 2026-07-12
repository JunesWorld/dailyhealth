package com.ecommerce.dailyhealth.domain.stats.controller;

import com.ecommerce.dailyhealth.domain.stats.dto.StatsResponse;
import com.ecommerce.dailyhealth.domain.stats.service.StatsService;
import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/frequency")
    public ResponseEntity<StatsResponse.FrequencyChart> getFrequency(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "MONTH") String range,
            @RequestParam(required = false) ExerciseCategory category) {
        return ResponseEntity.ok(statsService.getFrequency(userId, range, Optional.ofNullable(category)));
    }

    @GetMapping("/exercise/{exerciseName}")
    public ResponseEntity<StatsResponse.ExerciseChart> getExerciseChart(
            @PathVariable String exerciseName,
            @RequestParam Long userId) {
        return ResponseEntity.ok(statsService.getExerciseChart(userId, exerciseName));
    }
}
