package com.mohamedamr.taskmanager.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.mohamedamr.taskmanager.model.Task;
import com.mohamedamr.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired TaskRepository repository;

    private Task save(String title, TaskStatus status) {
        Task t = new Task();
        t.setTitle(title);
        t.setStatus(status);
        return repository.save(t);
    }

    @Test
    void findByStatusReturnsOnlyMatching() {
        save("a", TaskStatus.TODO);
        save("b", TaskStatus.DONE);
        save("c", TaskStatus.DONE);

        assertThat(repository.findByStatus(TaskStatus.DONE)).hasSize(2);
        assertThat(repository.findByStatus(TaskStatus.IN_PROGRESS)).isEmpty();
    }

    @Test
    void createdAtIsSetOnPersist() {
        Task saved = save("a", TaskStatus.TODO);
        assertThat(saved.getCreatedAt()).isNotNull();
    }
}
