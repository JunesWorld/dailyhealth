-- Reps Record: 세트별 개인 최고 기록 여부
ALTER TABLE workout_set
    ADD COLUMN is_personal_record BOOLEAN NOT NULL DEFAULT FALSE;

-- 색상 커스텀 설정
CREATE TABLE calendar_setting
(
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    user_id           BIGINT       NOT NULL,
    workout_color     VARCHAR(20)  NOT NULL DEFAULT '#4CAF50',
    rest_day_color    VARCHAR(20)  NOT NULL DEFAULT '#9E9E9E',
    no_record_color   VARCHAR(20)  NOT NULL DEFAULT '#EEEEEE',
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_calendar_setting_user (user_id)
);
