package com.example.demo.service;

import com.example.demo.exception.TaskNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void testUpdateTaskStatus(){
        //arrange
        Task task = new Task(1L,"Task","To Do");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        //act
        Task updatedTask = taskService.updateTaskStatus(1L,"In Progress");

        //assert
        assertNotNull(updatedTask);
        assertEquals("In Progress",updatedTask.getStatus());
        verify(taskRepository,times(1)).findById(1L);
        verify(taskRepository,times(1)).save(task);
    }

    @Test
    void testGetTaskById_TaskNotFound(){
        //arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        //act

        //assert
        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(1L));
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTaskById(){
        //arrange
        Task task = new Task(1L,"Task 1","To Do");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        //act
        Task t = taskService.getTaskById(1L);

        //assert
        assertEquals(1L, t.getId());
        assertEquals("Task 1",t.getTitle());
        assertEquals("To Do", t.getStatus());
        verify(taskRepository,times(1)).findById(1L);
    }

    @Test
    void testGetAllTasks(){
        //arrange
        List<Task> tasks = Arrays.asList(
                new Task(1L, "Task 1", "To Do"),
                new Task(2L, "Task 2", "In Progress"),
                new Task(3L, "Task 3", "Done")
        );

        when(taskRepository.findAll()).thenReturn(tasks);

        //act
        List<Task> tList = taskService.getAllTasks();

        //assert
        assertNotNull(tList);
        assertEquals(3,tList.size());
        verify(taskRepository,times(1)).findAll();
    }

    @Test
    void testCreateTask(){
        //arrange
        Task task = new Task(1L,"Task","To Do");
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        //act
        Task t = taskService.createTask(task);

        //assert
        assertNotNull(t);
        assertEquals("Task",t.getTitle());
        assertEquals("To Do",t.getStatus());
        verify(taskRepository,times(1)).save(task);
    }

    @Test
    void testDeleteTask(){
        //arrange
        Task task = new Task(1L,"Task","To Do");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        //act
        taskService.deleteTask(1L);

        //assert
        verify(taskRepository,times(1)).findById(1L);
        verify(taskRepository,times(1)).delete(task);
    }

    @Test
    void testDeleteTask_NotFound(){
        //arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        //act

        //assert
        assertThrows(TaskNotFoundException.class,()->taskService.deleteTask(1L));
        verify(taskRepository,times(1)).findById(1L);
    }

    @Test
    void testUpdateTask(){
        //arrange
        Task oldTask = new Task(1L, "Old Task", "To Do");
        Task newTask = new Task("New Task", "Done");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(oldTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //act
        Task updateTask = taskService.updateTask(1L, newTask);

        //assert
        assertNotNull(updateTask);
        assertEquals("New Task", updateTask.getTitle());
        assertEquals("Done",updateTask.getStatus());
        verify(taskRepository,times(1)).save(oldTask);
    }



}
