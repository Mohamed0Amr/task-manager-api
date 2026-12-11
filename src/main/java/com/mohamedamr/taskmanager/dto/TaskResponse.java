package com.mohamedamr.taskmanager.dto;

import com.mohamedamr.taskmanager.model.Task;
import com.mohamedamr.taskmanager.model.TaskStatus;
import java.time.Instant;

public record TaskResponse(Long id, String title, String description, TaskStatus status, Instant createdAt) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(), t.getCreatedAt());
    }
}
