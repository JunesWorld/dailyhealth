package com.ecommerce.dailyhealth.domain.workout.entity;

import com.ecommerce.dailyhealth.global.common.enums.WorkoutLogStatus;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "workout_log")
@Getter
@NoArgsConstructor
public class WorkoutLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private LocalDate logDate;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    private Integer durationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WorkoutLogStatus status;

    @Column(nullable = false)
    private Long totalVolume;

    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public WorkoutLog(Long userId, LocalDate logDate) {
        this.userId = userId;
        this.logDate = logDate;
        this.status = WorkoutLogStatus.IN_PROGRESS;
        this.totalVolume = 0L;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void startWorkout() {
        if (this.startedAt == null) {
            this.startedAt = LocalDateTime.now();
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void complete() {
        LocalDateTime start = this.startedAt != null ? this.startedAt : this.createdAt;
        this.finishedAt = LocalDateTime.now();
        this.durationSeconds = (int) ChronoUnit.SECONDS.between(start, this.finishedAt);
        this.status = WorkoutLogStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void markAsRestDay() {
        this.status = WorkoutLogStatus.REST_DAY;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateTotalVolume(long totalVolume) {
        this.totalVolume = totalVolume;
        this.updatedAt = LocalDateTime.now();
    }
}
