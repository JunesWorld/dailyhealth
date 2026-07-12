package com.ecommerce.dailyhealth.domain.routine.repository;

import com.ecommerce.dailyhealth.domain.routine.entity.RoutineEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoutineEntryRepository extends JpaRepository<RoutineEntry, Long> {

    List<RoutineEntry> findByRoutineIdOrderBySortOrderAsc(Long routineId);

    void deleteByRoutineId(Long routineId);
}
