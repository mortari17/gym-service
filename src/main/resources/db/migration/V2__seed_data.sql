-- Dados iniciais para facilitar os testes da API
INSERT INTO workouts (name, duration_minutes, difficulty, calories_burned, description) VALUES
    (N'Strength Training', 60, N'Intermediate', 450, N'Treino completo de força para o corpo todo'),
    (N'HIIT', 30, N'Hard', 400, N'Treino intervalado de alta intensidade'),
    (N'Mobilidade', 20, N'Easy', 100, N'Alongamento e mobilidade articular');

INSERT INTO exercises (name, muscle_group, repetitions, equipment, description) VALUES
    (N'Push-up', N'Chest', 15, N'None', N'Flexão tradicional, mãos na largura dos ombros'),
    (N'Squat', N'Legs', 12, N'Barbell', N'Agachamento livre com barra'),
    (N'Pull-up', N'Back', 8, N'Pull-up bar', N'Barra fixa com pegada pronada');
