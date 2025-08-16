package com.example.demo.repository;

import com.example.demo.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class TaskRepositoryTest {

    @Autowired
    TaskRepository taskRepository;
    @Test
    void testSaveTask(){
        //arrange
        Task task = new Task("Test Task","To Do");

        //act
        Task savedTask = taskRepository.save(task);

        //assert
        assertNotNull(savedTask);
        assertEquals("Test Task", savedTask.getTitle());
    }

    @Test
    void testDeleteTask(){
        //arrange
        Task task = new Task("Task to Delete","Done");
        taskRepository.save(task);

        //act
        taskRepository.delete(task);
        Optional<Task> deletedTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(deletedTask.isPresent());
    }

    @Test
    void testFindAllTask(){
        //arrange
        int n = 1;
        while(n<6){
            Task task = new Task("Task"+n,"To Do");
            taskRepository.save(task);
            n++;
        }
        //act
        List<Task> tasks = taskRepository.findAll();

        //assert
        assertEquals(5,tasks.size());
    }

    @Test
    void testFindById(){
        //arrange
        Task task = new Task("Task","To Do");
        taskRepository.save(task);

        //act
        Optional<Task> opTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(opTask.isEmpty());
        assertEquals(task.getId(), opTask.get().getId());
    }

    @Test
    void testUpdateTaskStatus(){
        //arrange
        Task task = new Task("Task","To Do");
        taskRepository.save(task);

        //act
        task.setStatus("Done");
        taskRepository.save(task);
        Optional<Task> updatedTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(updatedTask.isEmpty());
        assertEquals(task.getId(), updatedTask.get().getId());
    }
}
