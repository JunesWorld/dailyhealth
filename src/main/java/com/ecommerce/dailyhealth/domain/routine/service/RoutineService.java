package com.ecommerce.dailyhealth.domain.routine.service;

import com.ecommerce.dailyhealth.domain.routine.dto.RoutineRequest;
import com.ecommerce.dailyhealth.domain.routine.dto.RoutineResponse;
import com.ecommerce.dailyhealth.domain.routine.entity.Routine;
import com.ecommerce.dailyhealth.domain.routine.entity.RoutineEntry;
import com.ecommerce.dailyhealth.domain.routine.entity.RoutineSet;
import com.ecommerce.dailyhealth.domain.routine.repository.RoutineEntryRepository;
import com.ecommerce.dailyhealth.domain.routine.repository.RoutineRepository;
import com.ecommerce.dailyhealth.domain.routine.repository.RoutineSetRepository;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutEntry;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutLog;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutSet;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutEntryRepository;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutLogRepository;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutSetRepository;
import com.ecommerce.dailyhealth.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoutineService {

    private final RoutineRepository routineRepository;
    private final RoutineEntryRepository routineEntryRepository;
    private final RoutineSetRepository routineSetRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final WorkoutEntryRepository workoutEntryRepository;
    private final WorkoutSetRepository workoutSetRepository;

    @Transactional
    public RoutineResponse.Detail createRoutine(RoutineRequest.Create request) {
        Routine routine = Routine.builder()
                .userId(request.userId())
                .name(request.name())
                .build();
        routineRepository.save(routine);

        List<RoutineResponse.Entry> entries = request.entries().stream()
                .map(item -> saveRoutineEntry(routine, item))
                .toList();

        return RoutineResponse.Detail.of(routine, entries);
    }

    @Transactional(readOnly = true)
    public List<RoutineResponse.Summary> getRoutines(Long userId) {
        return routineRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(RoutineResponse.Summary::from).toList();
    }

    @Transactional
    public void applyRoutineToLog(Long routineId, Long logId) {
        WorkoutLog log = workoutLogRepository.findById(logId)
                .orElseThrow(() -> BusinessException.notFound("운동 일지를 찾을 수 없습니다."));

        workoutEntryRepository.deleteByWorkoutLogId(logId);

        List<RoutineEntry> routineEntries = routineEntryRepository.findByRoutineIdOrderBySortOrderAsc(routineId);
        for (RoutineEntry re : routineEntries) {
            WorkoutEntry entry = WorkoutEntry.builder()
                    .workoutLog(log)
                    .exerciseName(re.getExerciseName())
                    .category(re.getCategory())
                    .sortOrder(re.getSortOrder())
                    .restSeconds(re.getDefaultRestSeconds())
                    .build();
            workoutEntryRepository.save(entry);

            routineSetRepository.findByRoutineEntryIdOrderBySetNumberAsc(re.getId())
                    .forEach(rs -> {
                        WorkoutSet set = WorkoutSet.builder()
                                .workoutEntry(entry)
                                .setNumber(rs.getSetNumber())
                                .weightKg(rs.getDefaultWeightKg())
                                .reps(rs.getDefaultReps())
                                .build();
                        workoutSetRepository.save(set);
                    });
        }
    }

    @Transactional
    public void applyYesterdayToLog(Long userId, Long logId) {
        WorkoutLog log = workoutLogRepository.findById(logId)
                .orElseThrow(() -> BusinessException.notFound("운동 일지를 찾을 수 없습니다."));

        WorkoutLog yesterday = workoutLogRepository
                .findByUserIdAndLogDate(userId, LocalDate.now().minusDays(1))
                .orElseThrow(() -> BusinessException.notFound("어제 운동 기록이 없습니다."));

        List<WorkoutEntry> yesterdayEntries =
                workoutEntryRepository.findByWorkoutLogIdOrderBySortOrderAsc(yesterday.getId());

        for (WorkoutEntry ye : yesterdayEntries) {
            WorkoutEntry entry = WorkoutEntry.builder()
                    .workoutLog(log)
                    .exerciseName(ye.getExerciseName())
                    .category(ye.getCategory())
                    .sortOrder(ye.getSortOrder())
                    .restSeconds(ye.getRestSeconds())
                    .build();
            workoutEntryRepository.save(entry);

            workoutSetRepository.findByWorkoutEntryIdOrderBySetNumberAsc(ye.getId())
                    .forEach(ys -> {
                        WorkoutSet set = WorkoutSet.builder()
                                .workoutEntry(entry)
                                .setNumber(ys.getSetNumber())
                                .weightKg(ys.getWeightKg())
                                .reps(ys.getReps())
                                .build();
                        workoutSetRepository.save(set);
                    });
        }
    }

    @Transactional(readOnly = true)
    public RoutineResponse.Detail getRoutine(Long routineId) {
        Routine routine = routineRepository.findById(routineId)
                .orElseThrow(() -> BusinessException.notFound("루틴을 찾을 수 없습니다."));
        List<RoutineEntry> entries = routineEntryRepository.findByRoutineIdOrderBySortOrderAsc(routineId);
        List<RoutineResponse.Entry> entryResponses = entries.stream()
                .map(e -> {
                    List<RoutineResponse.Set> sets = routineSetRepository
                            .findByRoutineEntryIdOrderBySetNumberAsc(e.getId())
                            .stream().map(RoutineResponse.Set::from).toList();
                    return RoutineResponse.Entry.of(e, sets);
                }).toList();
        return RoutineResponse.Detail.of(routine, entryResponses);
    }

    @Transactional
    public RoutineResponse.Detail createFromLog(Long logId, RoutineRequest.SaveFromLog request) {
        WorkoutLog log = workoutLogRepository.findById(logId)
                .orElseThrow(() -> BusinessException.notFound("운동 일지를 찾을 수 없습니다."));

        Routine routine = Routine.builder()
                .userId(log.getUserId())
                .name(request.name())
                .build();
        routineRepository.save(routine);

        List<WorkoutEntry> entries = workoutEntryRepository.findByWorkoutLogIdOrderBySortOrderAsc(logId);
        List<RoutineResponse.Entry> routineEntries = entries.stream()
                .map(entry -> {
                    RoutineEntry re = RoutineEntry.builder()
                            .routine(routine)
                            .exerciseName(entry.getExerciseName())
                            .category(entry.getCategory())
                            .sortOrder(entry.getSortOrder())
                            .defaultRestSeconds(entry.getRestSeconds())
                            .build();
                    routineEntryRepository.save(re);

                    List<RoutineResponse.Set> sets = workoutSetRepository
                            .findByWorkoutEntryIdOrderBySetNumberAsc(entry.getId())
                            .stream().map(ws -> {
                                RoutineSet rs = RoutineSet.builder()
                                        .routineEntry(re)
                                        .setNumber(ws.getSetNumber())
                                        .defaultWeightKg(ws.getWeightKg())
                                        .defaultReps(ws.getReps())
                                        .build();
                                routineSetRepository.save(rs);
                                return RoutineResponse.Set.from(rs);
                            }).toList();

                    return RoutineResponse.Entry.of(re, sets);
                }).toList();

        return RoutineResponse.Detail.of(routine, routineEntries);
    }

    @Transactional
    public void deleteRoutine(Long routineId) {
        routineRepository.deleteById(routineId);
    }

    @Transactional
    public RoutineResponse.Detail updateRoutine(Long routineId, RoutineRequest.Update request) {
        Routine routine = routineRepository.findById(routineId)
                .orElseThrow(() -> BusinessException.notFound("루틴을 찾을 수 없습니다."));
        routine.rename(request.name());

        List<RoutineEntry> existingEntries = routineEntryRepository.findByRoutineIdOrderBySortOrderAsc(routineId);
        existingEntries.forEach(entry -> routineSetRepository.deleteByRoutineEntryId(entry.getId()));
        routineEntryRepository.deleteByRoutineId(routineId);

        List<RoutineResponse.Entry> entries = request.entries().stream()
                .map(item -> saveRoutineEntry(routine, item))
                .toList();

        return RoutineResponse.Detail.of(routine, entries);
    }

    private RoutineResponse.Entry saveRoutineEntry(Routine routine, RoutineRequest.EntryItem item) {
        RoutineEntry entry = RoutineEntry.builder()
                .routine(routine)
                .exerciseName(item.exerciseName())
                .category(item.category())
                .sortOrder(item.sortOrder())
                .defaultRestSeconds(item.defaultRestSeconds())
                .build();
        routineEntryRepository.save(entry);

        List<RoutineResponse.Set> sets = item.sets().stream()
                .map(s -> {
                    RoutineSet rs = RoutineSet.builder()
                            .routineEntry(entry)
                            .setNumber(s.setNumber())
                            .defaultWeightKg(s.defaultWeightKg())
                            .defaultReps(s.defaultReps())
                            .build();
                    routineSetRepository.save(rs);
                    return RoutineResponse.Set.from(rs);
                })
                .toList();

        return RoutineResponse.Entry.of(entry, sets);
    }
}
