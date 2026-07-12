package com.ecommerce.dailyhealth.domain.setting.dto;

import com.ecommerce.dailyhealth.domain.setting.entity.CalendarSetting;

public class CalendarSettingResponse {

    public record Detail(
            Long id,
            Long userId,
            String workoutColor,
            String restDayColor,
            String noRecordColor,
            String volumeTextColor,
            String textColor
    ) {
        public static Detail from(CalendarSetting setting) {
            return new Detail(
                    setting.getId(), setting.getUserId(),
                    setting.getWorkoutColor(), setting.getRestDayColor(),
                    setting.getNoRecordColor(), setting.getVolumeTextColor(),
                    setting.getTextColor()
            );
        }
    }
}
