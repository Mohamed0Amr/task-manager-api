package com.mohamedamr.taskmanager.repository;

import com.mohamedamr.taskmanager.model.Task;
import com.mohamedamr.taskmanager.model.TaskStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(TaskStatus status);
}
