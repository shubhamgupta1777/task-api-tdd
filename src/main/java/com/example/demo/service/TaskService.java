package com.example.demo.service;

import com.example.demo.exception.TaskNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task getTaskById(Long id){
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found, id: " + id));
    }

    public Task updateTaskStatus(long id, String status) {
        Task taskToUpdate = getTaskById(id);
        taskToUpdate.setStatus(status);
        return taskRepository.save(taskToUpdate);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public void deleteTask(long id) {
        Task taskToDelete = getTaskById(id);
        taskRepository.delete(taskToDelete);
    }

    public Task updateTask(Long id, Task newData) {
        Task existingTask = getTaskById(id);
        existingTask.setTitle(newData.getTitle());
        existingTask.setStatus(newData.getStatus());
        return taskRepository.save(existingTask);
    }
}
