package com.ecommerce.dailyhealth.domain.routine.entity;

import com.ecommerce.dailyhealth.global.common.enums.ExerciseCategory;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "routine_entry")
@Getter
@NoArgsConstructor
public class RoutineEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "routine_id", nullable = false)
    private Routine routine;

    @Column(nullable = false, length = 100)
    private String exerciseName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ExerciseCategory category;

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private int defaultRestSeconds;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public RoutineEntry(Routine routine, String exerciseName, ExerciseCategory category,
                        int sortOrder, int defaultRestSeconds) {
        this.routine = routine;
        this.exerciseName = exerciseName;
        this.category = category;
        this.sortOrder = sortOrder;
        this.defaultRestSeconds = defaultRestSeconds;
        this.createdAt = LocalDateTime.now();
    }
}
