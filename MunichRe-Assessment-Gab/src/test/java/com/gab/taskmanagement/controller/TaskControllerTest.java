package com.gab.taskmanagement.controller;

import com.gab.taskmanagement.entity.Task;
import com.gab.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void createsAndRetrievesTask() throws Exception {
        String payload = """
                {
                  "title": "Write README",
                  "description": "Document how to run the API",
                  "status": "TODO",
                  "dueDate": "2026-07-01",
                  "estimatedDurationMinutes": 45
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Write README"))
                .andExpect(jsonPath("$.createdAt").exists());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void putReplacesAllFieldsAndPreservesCreatedAt() throws Exception {
        long id = createTask("Original", "Initial description", "TODO", "2026-07-01", 45);
        Task before = repository.findById(id).orElseThrow();

        String payload = """
                {
                  "title": "Replacement",
                  "description": "New description",
                  "status": "IN_PROGRESS"
                }
                """;

        mockMvc.perform(put("/api/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Replacement"))
                .andExpect(jsonPath("$.description").value("New description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.dueDate").value(nullValue()))
                .andExpect(jsonPath("$.estimatedDurationMinutes").value(nullValue()))
                .andExpect(jsonPath("$.createdAt").value(before.getCreatedAt().toString()));
    }

    @Test
    void patchUpdatesOnlyProvidedFields() throws Exception {
        long id = createTask("Original", "Initial description", "TODO", "2026-07-01", 45);

        String payload = """
                {
                  "status": "DONE",
                  "estimatedDurationMinutes": 60
                }
                """;

        mockMvc.perform(patch("/api/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Original"))
                .andExpect(jsonPath("$.description").value("Initial description"))
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.dueDate").value("2026-07-01"))
                .andExpect(jsonPath("$.estimatedDurationMinutes").value(60));
    }

    @Test
    void deletesTask() throws Exception {
        long id = createTask(
                "Delete this task",
                "This task should be removed",
                "TODO",
                "2026-07-10",
                30
        );

        mockMvc.perform(delete("/api/tasks/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Task with id " + id + " was not found"));
    }

    @Test
    void returns404ForMissingTask() throws Exception {
        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task with id 999 was not found"));
    }

    @Test
    void buildsGreedyExecutionPlan() throws Exception {
        createTask("Urgent short", null, "TODO", "2026-06-29", 30);
        createTask("Urgent long", null, "TODO", "2026-06-29", 90);
        createTask("Later short", null, "TODO", "2026-07-05", 30);

        mockMvc.perform(get("/api/tasks/execution-plan?availableMinutes=60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableMinutes").value(60))
                .andExpect(jsonPath("$.usedMinutes").value(60))
                .andExpect(jsonPath("$.remainingMinutes").value(0))
                .andExpect(jsonPath("$.tasks", hasSize(2)))
                .andExpect(jsonPath("$.tasks[0].title").value("Urgent short"))
                .andExpect(jsonPath("$.tasks[1].title").value("Later short"));
    }

    private long createTask(String title, String description, String status, String dueDate, Integer duration) throws Exception {
        String descriptionJson = description == null ? "null" : "\"%s\"".formatted(description);
        String dueDateJson = dueDate == null ? "null" : "\"%s\"".formatted(dueDate);
        String durationJson = duration == null ? "null" : duration.toString();
        String payload = """
                {
                  "title": "%s",
                  "description": %s,
                  "status": "%s",
                  "dueDate": %s,
                  "estimatedDurationMinutes": %s
                }
                """.formatted(title, descriptionJson, status, dueDateJson, durationJson);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        return repository.findAll().get(0).getId();
    }
}
