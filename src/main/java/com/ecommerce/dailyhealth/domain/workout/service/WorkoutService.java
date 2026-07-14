package com.ecommerce.dailyhealth.domain.workout.service;

import com.ecommerce.dailyhealth.domain.workout.dto.WorkoutRequest;
import com.ecommerce.dailyhealth.domain.workout.dto.WorkoutResponse;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutEntry;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutLog;
import com.ecommerce.dailyhealth.domain.workout.entity.WorkoutSet;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutEntryRepository;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutLogRepository;
import com.ecommerce.dailyhealth.domain.workout.repository.WorkoutSetRepository;
import com.ecommerce.dailyhealth.global.common.enums.VolumeLevel;
import com.ecommerce.dailyhealth.global.common.enums.WorkoutLogStatus;
import com.ecommerce.dailyhealth.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutLogRepository workoutLogRepository;
    private final WorkoutEntryRepository workoutEntryRepository;
    private final WorkoutSetRepository workoutSetRepository;

    @Transactional
    public WorkoutResponse.Log startLog(WorkoutRequest.StartLog request) {
        LocalDate logDate = request.logDate() != null ? request.logDate() : LocalDate.now();
        workoutLogRepository.findByUserIdAndLogDate(request.userId(), logDate)
                .ifPresent(log -> { throw BusinessException.conflict("해당 날짜 운동 일지가 이미 존재합니다."); });

        WorkoutLog log = WorkoutLog.builder()
                .userId(request.userId())
                .logDate(logDate)
                .build();
        workoutLogRepository.save(log);
        return WorkoutResponse.Log.of(log, List.of());
    }

    @Transactional
    public void startWorkout(Long logId) {
        WorkoutLog log = findLog(logId);
        log.startWorkout();
    }

    @Transactional
    public WorkoutResponse.Log completeLog(Long logId) {
        WorkoutLog log = findLog(logId);
        if (log.getStatus() != WorkoutLogStatus.IN_PROGRESS) {
            throw BusinessException.badRequest("진행 중인 운동 일지만 완료할 수 있습니다.");
        }
        log.complete();
        recalculateTotalVolume(log);
        return buildLogResponse(log);
    }

    @Transactional
    public WorkoutResponse.Log markRestDay(Long userId, LocalDate logDate) {
        LocalDate date = logDate != null ? logDate : LocalDate.now();
        workoutLogRepository.findByUserIdAndLogDate(userId, date)
                .ifPresent(log -> { throw BusinessException.conflict("해당 날짜 기록이 이미 존재합니다."); });

        WorkoutLog log = WorkoutLog.builder()
                .userId(userId)
                .logDate(date)
                .build();
        log.markAsRestDay();
        workoutLogRepository.save(log);
        return WorkoutResponse.Log.of(log, List.of());
    }

    @Transactional(readOnly = true)
    public WorkoutResponse.Log getLog(Long userId, LocalDate date) {
        WorkoutLog log = workoutLogRepository.findByUserIdAndLogDate(userId, date)
                .orElseThrow(() -> BusinessException.notFound("해당 날짜의 운동 일지가 없습니다."));
        return buildLogResponse(log);
    }

    @Transactional(readOnly = true)
    public List<WorkoutResponse.CalendarDay> getCalendar(Long userId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        List<WorkoutLog> logs = workoutLogRepository.findByUserIdAndLogDateBetween(
                userId, ym.atDay(1), ym.atEndOfMonth());

        return logs.stream()
                .map(log -> new WorkoutResponse.CalendarDay(
                        log.getLogDate(),
                        log.getStatus(),
                        VolumeLevel.from(log.getTotalVolume()),
                        log.getTotalVolume()
                ))
                .toList();
    }

    @Transactional
    public WorkoutResponse.Entry addEntry(Long logId, WorkoutRequest.AddEntry request) {
        WorkoutLog log = findLog(logId);
        WorkoutEntry entry = WorkoutEntry.builder()
                .workoutLog(log)
                .exerciseName(request.exerciseName())
                .category(request.category())
                .sortOrder(request.sortOrder())
                .restSeconds(request.restSeconds())
                .build();
        workoutEntryRepository.save(entry);
        return WorkoutResponse.Entry.of(entry, List.of());
    }

    @Transactional
    public void updateEntryOrder(Long entryId, WorkoutRequest.UpdateEntryOrder request) {
        WorkoutEntry entry = findEntry(entryId);
        entry.updateOrder(request.sortOrder());
    }

    @Transactional
    public WorkoutResponse.Entry updateEntry(Long entryId, WorkoutRequest.UpdateEntry request) {
        WorkoutEntry entry = findEntry(entryId);
        entry.updateEntry(request.exerciseName(), request.restSeconds());
        List<WorkoutResponse.Set> sets = workoutSetRepository.findByWorkoutEntryIdOrderBySetNumberAsc(entryId)
                .stream().map(WorkoutResponse.Set::from).toList();
        return WorkoutResponse.Entry.of(entry, sets);
    }

    @Transactional
    public void deleteEntry(Long entryId) {
        WorkoutEntry entry = findEntry(entryId);
        workoutSetRepository.deleteByWorkoutEntryId(entryId);
        workoutEntryRepository.delete(entry);
        recalculateTotalVolume(entry.getWorkoutLog());
    }

    @Transactional
    public WorkoutResponse.Set addSet(Long entryId, WorkoutRequest.AddSet request) {
        WorkoutEntry entry = findEntry(entryId);
        WorkoutSet set = WorkoutSet.builder()
                .workoutEntry(entry)
                .setNumber(request.setNumber())
                .weightKg(request.weightKg())
                .reps(request.reps())
                .build();
        workoutSetRepository.save(set);
        updatePersonalRecord(entry.getWorkoutLog().getUserId(), entry.getExerciseName(), set);
        recalculateTotalVolume(entry.getWorkoutLog());
        return WorkoutResponse.Set.from(set);
    }

    @Transactional
    public WorkoutResponse.Set updateSet(Long setId, WorkoutRequest.UpdateSet request) {
        WorkoutSet set = findSet(setId);
        set.update(request.weightKg(), request.reps(), request.isCompleted());
        updatePersonalRecord(
                set.getWorkoutEntry().getWorkoutLog().getUserId(),
                set.getWorkoutEntry().getExerciseName(),
                set
        );
        recalculateTotalVolume(set.getWorkoutEntry().getWorkoutLog());
        return WorkoutResponse.Set.from(set);
    }

    @Transactional
    public void deleteSet(Long setId) {
        WorkoutSet set = findSet(setId);
        WorkoutLog log = set.getWorkoutEntry().getWorkoutLog();
        workoutSetRepository.delete(set);
        recalculateTotalVolume(log);
    }

    private void updatePersonalRecord(Long userId, String exerciseName, WorkoutSet newSet) {
        if (!newSet.isCompleted()) return;

        List<WorkoutSet> previousPRs = workoutSetRepository
                .findPersonalRecordsByUserIdAndExerciseName(userId, exerciseName);

        double currentBest = previousPRs.stream()
                .mapToDouble(WorkoutSet::estimatedOneRepMax)
                .max().orElse(0);

        if (newSet.estimatedOneRepMax() > currentBest) {
            previousPRs.forEach(pr -> pr.markAsPersonalRecord(false));
            newSet.markAsPersonalRecord(true);
        }
    }

    private void recalculateTotalVolume(WorkoutLog log) {
        List<WorkoutEntry> entries = workoutEntryRepository.findByWorkoutLogIdOrderBySortOrderAsc(log.getId());
        long total = entries.stream()
                .flatMap(e -> workoutSetRepository.findByWorkoutEntryIdOrderBySetNumberAsc(e.getId()).stream())
                .filter(WorkoutSet::isCompleted)
                .mapToLong(WorkoutSet::volume)
                .sum();
        log.updateTotalVolume(total);
    }

    private WorkoutResponse.Log buildLogResponse(WorkoutLog log) {
        List<WorkoutEntry> entries = workoutEntryRepository.findByWorkoutLogIdOrderBySortOrderAsc(log.getId());
        List<WorkoutResponse.Entry> entryResponses = entries.stream()
                .map(e -> {
                    List<WorkoutResponse.Set> sets = workoutSetRepository
                            .findByWorkoutEntryIdOrderBySetNumberAsc(e.getId())
                            .stream().map(WorkoutResponse.Set::from).toList();
                    return WorkoutResponse.Entry.of(e, sets);
                })
                .toList();
        return WorkoutResponse.Log.of(log, entryResponses);
    }

    private WorkoutLog findLog(Long logId) {
        return workoutLogRepository.findById(logId)
                .orElseThrow(() -> BusinessException.notFound("운동 일지를 찾을 수 없습니다."));
    }

    private WorkoutEntry findEntry(Long entryId) {
        return workoutEntryRepository.findById(entryId)
                .orElseThrow(() -> BusinessException.notFound("운동 항목을 찾을 수 없습니다."));
    }

    private WorkoutSet findSet(Long setId) {
        return workoutSetRepository.findById(setId)
                .orElseThrow(() -> BusinessException.notFound("세트를 찾을 수 없습니다."));
    }
}
