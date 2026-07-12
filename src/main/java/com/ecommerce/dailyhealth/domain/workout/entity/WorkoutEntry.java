package com.ecommerce.dailyhealth.domain.workout.entity;

import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "workout_entry")
@Getter
@NoArgsConstructor
public class WorkoutEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_log_id", nullable = false)
    private WorkoutLog workoutLog;

    @Column(nullable = false, length = 100)
    private String exerciseName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ExerciseCategory category;

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private int restSeconds;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public WorkoutEntry(WorkoutLog workoutLog, String exerciseName,
                        ExerciseCategory category, int sortOrder, int restSeconds) {
        this.workoutLog = workoutLog;
        this.exerciseName = exerciseName;
        this.category = category;
        this.sortOrder = sortOrder;
        this.restSeconds = restSeconds;
        this.createdAt = LocalDateTime.now();
    }

    public void updateOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void updateEntry(String exerciseName, int restSeconds) {
        this.exerciseName = exerciseName;
        this.restSeconds = restSeconds;
    }
}
