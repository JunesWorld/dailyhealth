package com.ecommerce.dailyhealth.domain.setting.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "calendar_setting")
@Getter
@NoArgsConstructor
public class CalendarSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, length = 20)
    private String workoutColor;

    @Column(nullable = false, length = 20)
    private String restDayColor;

    @Column(nullable = false, length = 20)
    private String noRecordColor;

    @Column(nullable = false, length = 20)
    private String volumeTextColor;

    @Column(nullable = false, length = 20)
    private String textColor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public CalendarSetting(Long userId, String workoutColor, String restDayColor, String noRecordColor, String volumeTextColor, String textColor) {
        this.userId = userId;
        this.workoutColor = workoutColor;
        this.restDayColor = restDayColor;
        this.noRecordColor = noRecordColor;
        this.volumeTextColor = volumeTextColor != null ? volumeTextColor : "#FFFFFF";
        this.textColor = textColor != null ? textColor : "#000000";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void update(String workoutColor, String restDayColor, String noRecordColor, String volumeTextColor, String textColor) {
        this.workoutColor = workoutColor;
        this.restDayColor = restDayColor;
        this.noRecordColor = noRecordColor;
        this.volumeTextColor = volumeTextColor != null ? volumeTextColor : "#FFFFFF";
        this.textColor = textColor != null ? textColor : "#000000";
        this.updatedAt = LocalDateTime.now();
    }
}
