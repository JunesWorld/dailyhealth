package com.ecommerce.dailyhealth.domain.exercise.entity;

import com.ecommerce.dailyhealth.global.common.enums.MuscleGroup;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "exercise")
@Getter
@NoArgsConstructor
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MuscleGroup muscleGroup;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public void updateName(String name) {
        this.name = name;
    }

    @Builder
    public Exercise(Long userId, String name, MuscleGroup muscleGroup) {
        this.userId = userId;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.createdAt = LocalDateTime.now();
    }
}
