package com.mohamedamr.taskmanager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mohamedamr.taskmanager.dto.TaskRequest;
import com.mohamedamr.taskmanager.exception.TaskNotFoundException;
import com.mohamedamr.taskmanager.model.Task;
import com.mohamedamr.taskmanager.model.TaskStatus;
import com.mohamedamr.taskmanager.repository.TaskRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskRepository repository;
    @InjectMocks TaskService service;

    private Task task(String title) {
        Task t = new Task();
        t.setTitle(title);
        return t;
    }

    @Test
    void createDefaultsStatusToTodo() {
        when(repository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        Task result = service.create(new TaskRequest("Write tests", "desc", null));

        assertThat(result.getTitle()).isEqualTo("Write tests");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void findAllWithoutFilterReturnsEverything() {
        when(repository.findAll()).thenReturn(List.of(task("a"), task("b")));
        assertThat(service.findAll(null)).hasSize(2);
    }

    @Test
    void findAllWithStatusUsesFilter() {
        when(repository.findByStatus(TaskStatus.DONE)).thenReturn(List.of(task("a")));
        assertThat(service.findAll(TaskStatus.DONE)).hasSize(1);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L)).isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void updateChangesFields() {
        Task existing = task("old");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Task result = service.update(1L, new TaskRequest("new", "d", TaskStatus.DONE));

        assertThat(result.getTitle()).isEqualTo("new");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repository.existsById(5L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(5L)).isInstanceOf(TaskNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteRemovesExisting() {
        when(repository.existsById(5L)).thenReturn(true);
        service.delete(5L);
        verify(repository).deleteById(5L);
    }
}
