package com.example.demo.integration;

import com.example.demo.repository.TaskRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.example.demo.model.Task;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;   // simulates HTTP calls

    @Autowired
    private TaskRepository taskRepository; // real repo (backed by H2 DB)

    @BeforeEach
    void cleanDb() {
        taskRepository.deleteAll(); // start fresh before each test
    }

    @Test
    void testCreateAndGetTask() throws Exception {
        // Create task (POST)
        Task task = new Task("Integration Task", "To Do");
        MvcResult result = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andReturn();   // capture the result

        // Get response content as string
        String responseBody = result.getResponse().getContentAsString();
        System.out.println("Response JSON: " + responseBody);

        // Fetch tasks (GET)
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Integration Task"))
                .andExpect(jsonPath("$[0].status").value("To Do"));
    }

    @Test
    void testUpdateTask() throws Exception {
        // Arrange: save directly to repo
        Task task = taskRepository.save(new Task("Old Task", "To Do"));

        // Update task (PUT)
        mockMvc.perform(put("/tasks/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated Task\",\"status\":\"Done\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.status").value("Done"));
    }

    @Test
    void testDeleteTask() throws Exception {
        // Arrange: save directly
        Task task = taskRepository.save(new Task("Delete Me", "To Do"));

        // Delete task (DELETE)
        mockMvc.perform(delete("/tasks/" + task.getId()))
                .andExpect(status().isNoContent());

        // Verify it's gone
        assertTrue(taskRepository.findById(task.getId()).isEmpty());
    }
}

