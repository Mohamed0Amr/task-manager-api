package com.mohamedamr.taskmanager.dto;

import com.mohamedamr.taskmanager.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 100, message = "title must be at most 100 characters")
        String title,
        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,
        TaskStatus status) {
}
