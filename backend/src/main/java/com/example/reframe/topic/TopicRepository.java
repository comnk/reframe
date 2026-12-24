package com.example.reframe.topic;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, UUID> {

}
