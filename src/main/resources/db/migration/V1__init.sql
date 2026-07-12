CREATE TABLE workout_log
(
    id               BIGINT         NOT NULL AUTO_INCREMENT,
    user_id          BIGINT         NOT NULL,
    log_date         DATE           NOT NULL,
    started_at       DATETIME,
    finished_at      DATETIME,
    duration_seconds INT,
    status           VARCHAR(20)    NOT NULL DEFAULT 'IN_PROGRESS',
    total_volume     BIGINT         NOT NULL DEFAULT 0,
    created_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_workout_log_user_date (user_id, log_date),
    INDEX idx_workout_log_user_id (user_id),
    INDEX idx_workout_log_log_date (log_date)
);

CREATE TABLE workout_entry
(
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    workout_log_id  BIGINT       NOT NULL,
    exercise_name   VARCHAR(100) NOT NULL,
    category        VARCHAR(50)  NOT NULL,
    sort_order      INT          NOT NULL DEFAULT 0,
    rest_seconds    INT          NOT NULL DEFAULT 60,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_workout_entry_log_id (workout_log_id)
);

CREATE TABLE workout_set
(
    id               BIGINT         NOT NULL AUTO_INCREMENT,
    workout_entry_id BIGINT         NOT NULL,
    set_number       INT            NOT NULL,
    weight_kg        DECIMAL(6, 2)  NOT NULL DEFAULT 0.00,
    reps             INT            NOT NULL DEFAULT 0,
    is_completed     BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_workout_set_entry_id (workout_entry_id)
);

CREATE TABLE routine
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    name       VARCHAR(100) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_routine_user_id (user_id)
);

CREATE TABLE routine_entry
(
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    routine_id           BIGINT       NOT NULL,
    exercise_name        VARCHAR(100) NOT NULL,
    category             VARCHAR(50)  NOT NULL,
    sort_order           INT          NOT NULL DEFAULT 0,
    default_rest_seconds INT          NOT NULL DEFAULT 60,
    created_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_routine_entry_routine_id (routine_id)
);

CREATE TABLE routine_set
(
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    routine_entry_id BIGINT        NOT NULL,
    set_number       INT           NOT NULL,
    default_weight_kg DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    default_reps     INT           NOT NULL DEFAULT 0,
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_routine_set_entry_id (routine_entry_id)
);
