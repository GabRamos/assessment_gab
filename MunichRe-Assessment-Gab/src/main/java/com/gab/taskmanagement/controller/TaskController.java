package com.gab.taskmanagement.controller;

import com.gab.taskmanagement.dto.ExecutionPlanResponse;
import com.gab.taskmanagement.dto.PatchTaskRequest;
import com.gab.taskmanagement.dto.ReplaceTaskRequest;
import com.gab.taskmanagement.dto.TaskRequest;
import com.gab.taskmanagement.dto.TaskResponse;
import com.gab.taskmanagement.service.TaskService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Validated
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<TaskResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TaskResponse findById(@PathVariable @Positive(message = "id must be greater than 0") Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TaskResponse replace(@PathVariable @Positive(message = "id must be greater than 0") Long id, @Valid @RequestBody ReplaceTaskRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TaskResponse patch(@PathVariable @Positive(message = "id must be greater than 0") Long id, @Valid @RequestBody PatchTaskRequest request) {
        return service.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive(message = "id must be greater than 0") Long id) {
        service.delete(id);
    }

    @GetMapping("/execution-plan")
    public ExecutionPlanResponse executionPlan(
            @RequestParam @Min(value = 1, message = "availableMinutes must be at least 1") int availableMinutes
    ) {
        return service.buildExecutionPlan(availableMinutes);
    }
}
