package com.example.reframe.learning_goal;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/goals")
public class LearningGoalController {
    @GetMapping
    public String getLearningGoals() {
        return new String();
    }

    @PostMapping
    public String postLearningGoals(@RequestBody String entity) {
        // TODO: process POST request

        return entity;
    }

    @GetMapping("/{id}")
    public String getLearningGoalById(@PathVariable String id) {
        return new String();
    }

    @PutMapping("/{id}")
    public String updateLearningGoal(@PathVariable String id, @RequestBody String entity) {
        // TODO: process PUT request

        return entity;
    }
}
