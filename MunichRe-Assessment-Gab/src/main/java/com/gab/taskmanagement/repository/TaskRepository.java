package com.gab.taskmanagement.repository;

import com.gab.taskmanagement.entity.Task;
import com.gab.taskmanagement.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatusAndDueDateIsNotNullAndEstimatedDurationMinutesIsNotNull(
            TaskStatus status
    );
}
