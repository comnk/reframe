package com.example.reframe.learning_goal;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningGoalRepository extends JpaRepository<LearningGoal, UUID> {

}
