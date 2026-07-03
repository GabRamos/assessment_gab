package com.gab.taskmanagement.dto;

import com.gab.taskmanagement.entity.TaskStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReplaceTaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 120, message = "title must be at most 120 characters")
        String title,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        @NotNull(message = "status is required for a full replacement")
        TaskStatus status,

        LocalDate dueDate,

        @Min(value = 1, message = "estimatedDurationMinutes must be at least 1")
        Integer estimatedDurationMinutes
) {
}
