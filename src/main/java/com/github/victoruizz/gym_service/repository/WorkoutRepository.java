package com.github.victoruizz.gym_service.repository;

import com.github.victoruizz.gym_service.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByDifficultyIgnoreCase(String difficulty);
}
