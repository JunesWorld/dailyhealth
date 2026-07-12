package com.ecommerce.dailyhealth.domain.workout.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "workout_set")
@Getter
@NoArgsConstructor
public class WorkoutSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_entry_id", nullable = false)
    private WorkoutEntry workoutEntry;

    @Column(nullable = false)
    private int setNumber;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal weightKg;

    @Column(nullable = false)
    private int reps;

    @Column(nullable = false)
    private boolean isCompleted;

    @Column(nullable = false)
    private boolean isPersonalRecord;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public WorkoutSet(WorkoutEntry workoutEntry, int setNumber, BigDecimal weightKg, int reps) {
        this.workoutEntry = workoutEntry;
        this.setNumber = setNumber;
        this.weightKg = weightKg;
        this.reps = reps;
        this.isCompleted = false;
        this.createdAt = LocalDateTime.now();
    }

    public void update(BigDecimal weightKg, int reps, boolean isCompleted) {
        this.weightKg = weightKg;
        this.reps = reps;
        this.isCompleted = isCompleted;
    }

    public void markAsPersonalRecord(boolean isPersonalRecord) {
        this.isPersonalRecord = isPersonalRecord;
    }

    public long volume() {
        return weightKg.multiply(BigDecimal.valueOf(reps)).longValue();
    }

    /** Epley: 1RM = 무게 × (1 + 횟수 / 30) */
    public double estimatedOneRepMax() {
        if (reps == 1) return weightKg.doubleValue();
        return weightKg.doubleValue() * (1 + reps / 30.0);
    }
}
