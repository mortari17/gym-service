package com.github.victoruizz.gym_service.controller;

import com.github.victoruizz.gym_service.model.Workout;
import com.github.victoruizz.gym_service.repository.WorkoutRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutRepository workoutRepository;

    public WorkoutController(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @GetMapping
    public List<Workout> findAll(@RequestParam(required = false) String difficulty) {
        if (difficulty != null && !difficulty.isBlank()) {
            return workoutRepository.findByDifficultyIgnoreCase(difficulty);
        }
        return workoutRepository.findAll();
    }

    @GetMapping("/{id}")
    public Workout findById(@PathVariable Long id) {
        return workoutRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Workout create(@Valid @RequestBody Workout workout) {
        workout.setId(null);
        return workoutRepository.save(workout);
    }

    @PutMapping("/{id}")
    public Workout update(@PathVariable Long id, @Valid @RequestBody Workout workout) {
        if (!workoutRepository.existsById(id)) {
            throw notFound(id);
        }
        workout.setId(id);
        return workoutRepository.save(workout);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!workoutRepository.existsById(id)) {
            throw notFound(id);
        }
        workoutRepository.deleteById(id);
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Workout " + id + " not found");
    }
}
