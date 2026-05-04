package com.github.victoruizz.gym_service.controller;

import com.github.victoruizz.gym_service.model.Workout;
import com.github.victoruizz.gym_service.repository.WorkoutRepository;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutRepository workoutRepository;

    public WorkoutController(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @GetMapping
    public List<Workout> findAll() {
        return workoutRepository.findAll();
    }

    @GetMapping("/{id}")
    public Workout findById(@PathVariable Long id) {
        return workoutRepository.findById(id).orElseThrow();
    }

    @PostMapping
    public Workout create(@RequestBody Workout workout) {
        workout.setId(null);
        return workoutRepository.save(workout);
    }

    @PutMapping("/{id}")
    public Workout update(@PathVariable Long id, @RequestBody Workout workout) {
        workout.setId(id);
        return workoutRepository.save(workout);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        workoutRepository.deleteById(id);
    }
}
