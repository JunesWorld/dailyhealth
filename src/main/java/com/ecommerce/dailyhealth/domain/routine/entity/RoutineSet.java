package com.ecommerce.dailyhealth.domain.routine.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "routine_set")
@Getter
@NoArgsConstructor
public class RoutineSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "routine_entry_id", nullable = false)
    private RoutineEntry routineEntry;

    @Column(nullable = false)
    private int setNumber;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal defaultWeightKg;

    @Column(nullable = false)
    private int defaultReps;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public RoutineSet(RoutineEntry routineEntry, int setNumber,
                      BigDecimal defaultWeightKg, int defaultReps) {
        this.routineEntry = routineEntry;
        this.setNumber = setNumber;
        this.defaultWeightKg = defaultWeightKg;
        this.defaultReps = defaultReps;
        this.createdAt = LocalDateTime.now();
    }
}
