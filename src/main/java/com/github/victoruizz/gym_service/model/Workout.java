package com.github.victoruizz.gym_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "workouts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer durationMinutes;

    @NotBlank
    @Size(max = 30)
    @Column(nullable = false, length = 30)
    private String difficulty;

    @PositiveOrZero
    @Column(nullable = true)
    private Integer caloriesBurned;

    @Size(max = 500)
    @Column(nullable = true, length = 500)
    private String description;
}
