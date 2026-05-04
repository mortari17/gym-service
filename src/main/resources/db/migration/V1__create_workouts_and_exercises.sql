-- Tabela: workouts (entidade Workout)
CREATE TABLE workouts (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    name             VARCHAR(100) NOT NULL,
    duration_minutes INT          NOT NULL,
    difficulty       VARCHAR(30)  NOT NULL,
    calories_burned  INT          NULL,
    description      VARCHAR(500) NULL,
    CONSTRAINT pk_workouts PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Tabela: exercises (entidade Exercise)
CREATE TABLE exercises (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    muscle_group VARCHAR(50)  NOT NULL,
    repetitions  INT          NOT NULL,
    equipment    VARCHAR(50)  NULL,
    description  VARCHAR(500) NULL,
    CONSTRAINT pk_exercises PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
