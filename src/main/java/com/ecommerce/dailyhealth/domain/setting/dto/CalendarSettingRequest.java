package com.ecommerce.dailyhealth.domain.setting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CalendarSettingRequest {

    private static final String HEX_COLOR = "^#[0-9A-Fa-f]{6}$";

    public record Upsert(
            @NotNull Long userId,
            @NotBlank @Pattern(regexp = HEX_COLOR, message = "HEX 색상 코드 형식이어야 합니다 (예: #4CAF50)")
            String workoutColor,
            @NotBlank @Pattern(regexp = HEX_COLOR, message = "HEX 색상 코드 형식이어야 합니다 (예: #9E9E9E)")
            String restDayColor,
            @NotBlank @Pattern(regexp = HEX_COLOR, message = "HEX 색상 코드 형식이어야 합니다 (예: #EEEEEE)")
            String noRecordColor,
            @NotBlank @Pattern(regexp = HEX_COLOR, message = "HEX 색상 코드 형식이어야 합니다 (예: #FFFFFF)")
            String volumeTextColor,
            @NotBlank @Pattern(regexp = HEX_COLOR, message = "HEX 색상 코드 형식이어야 합니다 (예: #000000)")
            String textColor
    ) {}
}
