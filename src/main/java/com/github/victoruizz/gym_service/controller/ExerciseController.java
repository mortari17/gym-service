package com.github.victoruizz.gym_service.controller;

import com.github.victoruizz.gym_service.model.Exercise;
import com.github.victoruizz.gym_service.repository.ExerciseRepository;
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
@RequestMapping("/exercises")
public class ExerciseController {

    private final ExerciseRepository exerciseRepository;

    public ExerciseController(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    @GetMapping
    public List<Exercise> findAll(@RequestParam(required = false) String muscleGroup) {
        if (muscleGroup != null && !muscleGroup.isBlank()) {
            return exerciseRepository.findByMuscleGroupIgnoreCase(muscleGroup);
        }
        return exerciseRepository.findAll();
    }

    @GetMapping("/{id}")
    public Exercise findById(@PathVariable Long id) {
        return exerciseRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Exercise create(@Valid @RequestBody Exercise exercise) {
        exercise.setId(null);
        return exerciseRepository.save(exercise);
    }

    @PutMapping("/{id}")
    public Exercise update(@PathVariable Long id, @Valid @RequestBody Exercise exercise) {
        if (!exerciseRepository.existsById(id)) {
            throw notFound(id);
        }
        exercise.setId(id);
        return exerciseRepository.save(exercise);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!exerciseRepository.existsById(id)) {
            throw notFound(id);
        }
        exerciseRepository.deleteById(id);
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Exercise " + id + " not found");
    }
}
