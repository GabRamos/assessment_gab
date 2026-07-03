package com.gab.taskmanagement.dto;

import com.gab.taskmanagement.entity.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Instant createdAt,
        LocalDate dueDate,
        Integer estimatedDurationMinutes
) {
}
