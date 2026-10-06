-- Tabela: workouts (entidade Workout)
CREATE TABLE workouts (
    id               BIGINT        IDENTITY(1,1) NOT NULL,
    name             NVARCHAR(100) NOT NULL,
    duration_minutes INT           NOT NULL,
    difficulty       NVARCHAR(30)  NOT NULL,
    calories_burned  INT           NULL,
    description      NVARCHAR(500) NULL,
    CONSTRAINT pk_workouts PRIMARY KEY (id)
);

-- Tabela: exercises (entidade Exercise)
CREATE TABLE exercises (
    id           BIGINT        IDENTITY(1,1) NOT NULL,
    name         NVARCHAR(100) NOT NULL,
    muscle_group NVARCHAR(50)  NOT NULL,
    repetitions  INT           NOT NULL,
    equipment    NVARCHAR(50)  NULL,
    description  NVARCHAR(500) NULL,
    CONSTRAINT pk_exercises PRIMARY KEY (id)
);
