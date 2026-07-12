package com.ecommerce.dailyhealth.domain.routine.repository;

import com.ecommerce.dailyhealth.domain.routine.entity.Routine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoutineRepository extends JpaRepository<Routine, Long> {

    List<Routine> findByUserIdOrderByCreatedAtDesc(Long userId);
}
