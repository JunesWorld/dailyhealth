package com.ecommerce.dailyhealth.domain.workout.controller;

import com.ecommerce.dailyhealth.domain.workout.dto.WorkoutRequest;
import com.ecommerce.dailyhealth.domain.workout.dto.WorkoutResponse;
import com.ecommerce.dailyhealth.domain.workout.service.WorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/workout")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    @PostMapping("/logs")
    public ResponseEntity<WorkoutResponse.Log> startLog(@Valid @RequestBody WorkoutRequest.StartLog request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.startLog(request));
    }

    @PatchMapping("/logs/{logId}/start")
    public ResponseEntity<Void> startWorkout(@PathVariable Long logId) {
        workoutService.startWorkout(logId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/logs/{logId}/done")
    public ResponseEntity<WorkoutResponse.Log> completeLog(@PathVariable Long logId) {
        return ResponseEntity.ok(workoutService.completeLog(logId));
    }

    @PatchMapping("/logs/rest")
    public ResponseEntity<WorkoutResponse.Log> markRestDay(
            @RequestParam Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate logDate) {
        return ResponseEntity.ok(workoutService.markRestDay(userId, logDate));
    }

    @GetMapping("/logs/{logDate}")
    public ResponseEntity<WorkoutResponse.Log> getLog(
            @RequestParam Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate logDate) {
        return ResponseEntity.ok(workoutService.getLog(userId, logDate));
    }

    @GetMapping("/calendar")
    public ResponseEntity<List<WorkoutResponse.CalendarDay>> getCalendar(
            @RequestParam Long userId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(workoutService.getCalendar(userId, year, month));
    }

    @PostMapping("/logs/{logId}/entries")
    public ResponseEntity<WorkoutResponse.Entry> addEntry(
            @PathVariable Long logId,
            @Valid @RequestBody WorkoutRequest.AddEntry request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.addEntry(logId, request));
    }

    @PatchMapping("/entries/{entryId}")
    public ResponseEntity<WorkoutResponse.Entry> updateEntry(
            @PathVariable Long entryId,
            @Valid @RequestBody WorkoutRequest.UpdateEntry request) {
        return ResponseEntity.ok(workoutService.updateEntry(entryId, request));
    }

    @PatchMapping("/entries/{entryId}/order")
    public ResponseEntity<Void> updateEntryOrder(
            @PathVariable Long entryId,
            @Valid @RequestBody WorkoutRequest.UpdateEntryOrder request) {
        workoutService.updateEntryOrder(entryId, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/entries/{entryId}")
    public ResponseEntity<Void> deleteEntry(@PathVariable Long entryId) {
        workoutService.deleteEntry(entryId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/entries/{entryId}/sets")
    public ResponseEntity<WorkoutResponse.Set> addSet(
            @PathVariable Long entryId,
            @Valid @RequestBody WorkoutRequest.AddSet request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.addSet(entryId, request));
    }

    @PatchMapping("/sets/{setId}")
    public ResponseEntity<WorkoutResponse.Set> updateSet(
            @PathVariable Long setId,
            @Valid @RequestBody WorkoutRequest.UpdateSet request) {
        return ResponseEntity.ok(workoutService.updateSet(setId, request));
    }

    @DeleteMapping("/sets/{setId}")
    public ResponseEntity<Void> deleteSet(@PathVariable Long setId) {
        workoutService.deleteSet(setId);
        return ResponseEntity.noContent().build();
    }
}
