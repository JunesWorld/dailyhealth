package com.ecommerce.dailyhealth.domain.routine.controller;

import com.ecommerce.dailyhealth.domain.routine.dto.RoutineRequest;
import com.ecommerce.dailyhealth.domain.routine.dto.RoutineResponse;
import com.ecommerce.dailyhealth.domain.routine.service.RoutineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routines")
@RequiredArgsConstructor
public class RoutineController {

    private final RoutineService routineService;

    @PostMapping
    public ResponseEntity<RoutineResponse.Detail> createRoutine(@Valid @RequestBody RoutineRequest.Create request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routineService.createRoutine(request));
    }

    @GetMapping
    public ResponseEntity<List<RoutineResponse.Summary>> getRoutines(@RequestParam Long userId) {
        return ResponseEntity.ok(routineService.getRoutines(userId));
    }

    @PostMapping("/{routineId}/apply/{logId}")
    public ResponseEntity<Void> applyRoutine(
            @PathVariable Long routineId,
            @PathVariable Long logId) {
        routineService.applyRoutineToLog(routineId, logId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/from-yesterday/{logId}")
    public ResponseEntity<Void> applyYesterday(
            @RequestParam Long userId,
            @PathVariable Long logId) {
        routineService.applyYesterdayToLog(userId, logId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{routineId}")
    public ResponseEntity<RoutineResponse.Detail> getRoutine(@PathVariable Long routineId) {
        return ResponseEntity.ok(routineService.getRoutine(routineId));
    }

    @PostMapping("/from-log/{logId}")
    public ResponseEntity<RoutineResponse.Detail> saveFromLog(
            @PathVariable Long logId,
            @Valid @RequestBody RoutineRequest.SaveFromLog request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routineService.createFromLog(logId, request));
    }

    @DeleteMapping("/{routineId}")
    public ResponseEntity<Void> deleteRoutine(@PathVariable Long routineId) {
        routineService.deleteRoutine(routineId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{routineId}/name")
    public ResponseEntity<RoutineResponse.Summary> updateName(
            @PathVariable Long routineId,
            @Valid @RequestBody RoutineRequest.UpdateName request) {
        return ResponseEntity.ok(routineService.updateName(routineId, request));
    }
}
