package com.gab.taskmanagement.service;

import com.gab.taskmanagement.dto.ExecutionPlanResponse;
import com.gab.taskmanagement.dto.PatchTaskRequest;
import com.gab.taskmanagement.dto.ReplaceTaskRequest;
import com.gab.taskmanagement.dto.TaskRequest;
import com.gab.taskmanagement.dto.TaskResponse;
import com.gab.taskmanagement.entity.Task;
import com.gab.taskmanagement.entity.TaskStatus;
import com.gab.taskmanagement.exception.TaskNotFoundException;
import com.gab.taskmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository repository;
    private final TaskMapper mapper;

    public TaskService(TaskRepository repository, TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        Task task = mapper.toEntity(request);
        return mapper.toResponse(repository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(Long id) {
        return mapper.toResponse(getTask(id));
    }

    @Transactional
    public TaskResponse replace(Long id, ReplaceTaskRequest request) {
        Task task = getTask(id);
        mapper.replaceEntity(task, request);
        return mapper.toResponse(task);
    }

    @Transactional
    public TaskResponse patch(Long id, PatchTaskRequest request) {
        Task task = getTask(id);
        mapper.patchEntity(task, request);
        return mapper.toResponse(task);
    }

    @Transactional
    public void delete(Long id) {
        Task task = getTask(id);
        repository.delete(task);
    }

    @Transactional(readOnly = true)
    public ExecutionPlanResponse buildExecutionPlan(int availableMinutes) {
        List<Task> candidates = repository
                .findByStatusAndDueDateIsNotNullAndEstimatedDurationMinutesIsNotNull(TaskStatus.TODO)
                .stream()
                .sorted(Comparator
                        .comparing(Task::getDueDate)
                        .thenComparing(Task::getEstimatedDurationMinutes)
                        .thenComparing(Task::getCreatedAt))
                .toList();

        List<Task> selected = new java.util.ArrayList<>();
        int usedMinutes = 0;
        for (Task task : candidates) {
            int duration = task.getEstimatedDurationMinutes();
            if (usedMinutes + duration <= availableMinutes) {
                selected.add(task);
                usedMinutes += duration;
            }
        }

        return new ExecutionPlanResponse(
                availableMinutes,
                usedMinutes,
                availableMinutes - usedMinutes,
                selected.stream().map(mapper::toResponse).toList()
        );
    }

    private Task getTask(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}
