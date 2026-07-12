package com.ecommerce.dailyhealth.domain.setting.controller;

import com.ecommerce.dailyhealth.domain.setting.dto.CalendarSettingRequest;
import com.ecommerce.dailyhealth.domain.setting.dto.CalendarSettingResponse;
import com.ecommerce.dailyhealth.domain.setting.service.CalendarSettingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings/calendar")
@RequiredArgsConstructor
public class CalendarSettingController {

    private final CalendarSettingService calendarSettingService;

    @PutMapping
    public ResponseEntity<CalendarSettingResponse.Detail> upsert(
            @Valid @RequestBody CalendarSettingRequest.Upsert request) {
        return ResponseEntity.ok(calendarSettingService.upsert(request));
    }

    @GetMapping
    public ResponseEntity<CalendarSettingResponse.Detail> getSetting(@RequestParam Long userId) {
        return ResponseEntity.ok(calendarSettingService.getSetting(userId));
    }
}
