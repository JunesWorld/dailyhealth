package com.ecommerce.dailyhealth.domain.exercise.dto;

import com.ecommerce.dailyhealth.domain.exercise.entity.Exercise;
import com.ecommerce.dailyhealth.global.common.enums.MuscleGroup;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExerciseResponse {

    public record Item(
            Long id,
            String name,
            MuscleGroup muscleGroup
    ) {
        public static Item from(Exercise e) {
            return new Item(e.getId(), e.getName(), e.getMuscleGroup());
        }
    }

    public record ByMuscleGroup(
            MuscleGroup muscleGroup,
            List<Item> exercises
    ) {}

    public static List<ByMuscleGroup> groupByMuscle(List<Exercise> exercises) {
        Map<MuscleGroup, List<Item>> grouped = exercises.stream()
                .collect(Collectors.groupingBy(
                        Exercise::getMuscleGroup,
                        Collectors.mapping(Item::from, Collectors.toList())
                ));
        return grouped.entrySet().stream()
                .map(e -> new ByMuscleGroup(e.getKey(), e.getValue()))
                .toList();
    }
}
