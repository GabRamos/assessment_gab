package com.gab.taskmanagement.service;

import com.gab.taskmanagement.dto.PatchTaskRequest;
import com.gab.taskmanagement.dto.ReplaceTaskRequest;
import com.gab.taskmanagement.dto.TaskRequest;
import com.gab.taskmanagement.dto.TaskResponse;
import com.gab.taskmanagement.entity.Task;
import com.gab.taskmanagement.entity.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    public Task toEntity(TaskRequest request) {
        TaskStatus status = request.status() == null ? TaskStatus.TODO : request.status();
        return new Task(
                normalizeTitle(request.title()),
                normalizeDescription(request.description()),
                status,
                request.dueDate(),
                request.estimatedDurationMinutes()
        );
    }

    public void replaceEntity(Task task, ReplaceTaskRequest request) {
        task.setTitle(normalizeTitle(request.title()));
        task.setDescription(normalizeDescription(request.description()));
        task.setStatus(request.status());
        task.setDueDate(request.dueDate());
        task.setEstimatedDurationMinutes(request.estimatedDurationMinutes());
    }

    public void patchEntity(Task task, PatchTaskRequest request) {
        if (request.title() != null) {
            task.setTitle(normalizeTitle(request.title()));
        }
        if (request.description() != null) {
            task.setDescription(normalizeDescription(request.description()));
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
        if (request.estimatedDurationMinutes() != null) {
            task.setEstimatedDurationMinutes(request.estimatedDurationMinutes());
        }
    }

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getDueDate(),
                task.getEstimatedDurationMinutes()
        );
    }

    private String normalizeTitle(String title) {
        return title.trim();
    }

    private String normalizeDescription(String description) {
        return description == null ? null : description.trim();
    }
}
