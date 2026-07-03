package com.gab.taskmanagement.dto;

import com.gab.taskmanagement.entity.TaskStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatchTaskRequest(
        @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
        @Size(max = 120, message = "title must be at most 120 characters")
        String title,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        TaskStatus status,

        LocalDate dueDate,

        @Min(value = 1, message = "estimatedDurationMinutes must be at least 1")
        Integer estimatedDurationMinutes
) {
        @AssertTrue(message = "at least one field must be provided for PATCH")
        public boolean isPatchNotEmpty() {
                return title != null
                        || description != null
                        || status != null
                        || dueDate != null
                        || estimatedDurationMinutes != null;
        }
}
