package com.ecommerce.dailyhealth.domain.setting.repository;

import com.ecommerce.dailyhealth.domain.setting.entity.CalendarSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CalendarSettingRepository extends JpaRepository<CalendarSetting, Long> {

    Optional<CalendarSetting> findByUserId(Long userId);
}
