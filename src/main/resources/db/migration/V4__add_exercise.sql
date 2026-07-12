CREATE TABLE exercise
(
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NOT NULL,
    name         VARCHAR(100) NOT NULL,
    muscle_group VARCHAR(30)  NOT NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_exercise_user_name (user_id, name),
    INDEX idx_exercise_user_muscle (user_id, muscle_group)
);
