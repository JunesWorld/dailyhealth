package com.ecommerce.dailyhealth.domain.routine.repository;

import com.ecommerce.dailyhealth.domain.routine.entity.RoutineSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoutineSetRepository extends JpaRepository<RoutineSet, Long> {

    List<RoutineSet> findByRoutineEntryIdOrderBySetNumberAsc(Long routineEntryId);

    void deleteByRoutineEntryId(Long routineEntryId);
}
