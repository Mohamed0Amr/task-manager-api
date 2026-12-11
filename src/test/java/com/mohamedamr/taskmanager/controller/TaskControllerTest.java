package com.mohamedamr.taskmanager.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mohamedamr.taskmanager.exception.TaskNotFoundException;
import com.mohamedamr.taskmanager.model.Task;
import com.mohamedamr.taskmanager.service.TaskService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired MockMvc mvc;
    @MockBean TaskService service;

    private Task task(String title) {
        Task t = new Task();
        t.setId(1L);
        t.setTitle(title);
        return t;
    }

    @Test
    void listReturnsTasks() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(task("a")));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("a"));
    }

    @Test
    void getUnknownReturns404() throws Exception {
        when(service.findById(9L)).thenThrow(new TaskNotFoundException(9L));

        mvc.perform(get("/api/tasks/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id 9"));
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        when(service.create(any())).thenReturn(task("new"));

        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"new\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/1"))
                .andExpect(jsonPath("$.title").value("new"));
    }

    @Test
    void createWithBlankTitleReturns400() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{bad"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteUnknownReturns404() throws Exception {
        doThrow(new TaskNotFoundException(3L)).when(service).delete(3L);
        mvc.perform(delete("/api/tasks/3")).andExpect(status().isNotFound());
    }
}
