package com.ecommerce.dailyhealth.domain.setting.service;

import com.ecommerce.dailyhealth.domain.setting.dto.CalendarSettingRequest;
import com.ecommerce.dailyhealth.domain.setting.dto.CalendarSettingResponse;
import com.ecommerce.dailyhealth.domain.setting.entity.CalendarSetting;
import com.ecommerce.dailyhealth.domain.setting.repository.CalendarSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CalendarSettingService {

    private final CalendarSettingRepository calendarSettingRepository;

    @Transactional
    public CalendarSettingResponse.Detail upsert(CalendarSettingRequest.Upsert request) {
        CalendarSetting setting = calendarSettingRepository.findByUserId(request.userId())
                .map(existing -> {
                    existing.update(request.workoutColor(), request.restDayColor(),
                            request.noRecordColor(), request.volumeTextColor(), request.textColor());
                    return existing;
                })
                .orElseGet(() -> calendarSettingRepository.save(
                        CalendarSetting.builder()
                                .userId(request.userId())
                                .workoutColor(request.workoutColor())
                                .restDayColor(request.restDayColor())
                                .noRecordColor(request.noRecordColor())
                                .volumeTextColor(request.volumeTextColor())
                                .textColor(request.textColor())
                                .build()
                ));
        return CalendarSettingResponse.Detail.from(setting);
    }

    @Transactional(readOnly = true)
    public CalendarSettingResponse.Detail getSetting(Long userId) {
        return calendarSettingRepository.findByUserId(userId)
                .map(CalendarSettingResponse.Detail::from)
                .orElseGet(() -> new CalendarSettingResponse.Detail(null, userId,
                        "#4CAF50", "#9E9E9E", "#EEEEEE", "#FFFFFF", "#000000"));
    }
}
