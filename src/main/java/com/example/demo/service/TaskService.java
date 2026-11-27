
package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // 1. Add Task
    public String addTask(Task task) {

        validateTask(task);

        taskRepository.addTask(task);

        return "Task added successfully";
    }

    // 2. Get All Tasks
    public List<Task> getAllTasks() {

        return taskRepository.getAllTasks();
    }

    // 3. Get Task By ID
    public Task getTaskById(int taskId) {

        return taskRepository.getTaskById(taskId)
                .orElseThrow(() ->
                    new java.util.NoSuchElementException(
                        "Task not found with ID: " + taskId));
    }

    // 4. Update Task
    public String updateTask(int taskId, Task task) {

        getTaskById(taskId);

        validateTask(task);

        taskRepository.updateTask(taskId, task);

        return "Task updated successfully";
    }

    // 5. Delete Task
    public String deleteTask(int taskId) {

        int result = taskRepository.deleteTask(taskId);

        if (result == 0) {
            throw new java.util.NoSuchElementException(
                "Task not found with ID: " + taskId);
        }

        return "Task deleted successfully";
    }

    // 6. Search By Title
    public List<Task> searchTasks(String title) {

        return taskRepository.searchTasks(title);
    }

    // 7. Filter By Status
    public List<Task> filterByStatus(String status) {

        return taskRepository.filterByStatus(status);
    }

    // 8. Filter By Priority
    public List<Task> filterByPriority(String priority) {

        return taskRepository.filterByPriority(priority);
    }

    // 9. Combined Search and Filter
    public List<Task> filterTasks(
            String title, String status, String priority) {

        return taskRepository.filterTasks(
                title, status, priority);
    }

    // 10. Task Validation
    private void validateTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task data is required");
        }

        // Title Validation
        if (task.getTitle() == null ||
                task.getTitle().isBlank()) {

            throw new IllegalArgumentException(
                    "Task title is required");
        }

        task.setTitle(task.getTitle().trim());

        if (task.getTitle().length() > 150) {

            throw new IllegalArgumentException(
                    "Title cannot exceed 150 characters");
        }

        // Default Status
        if (task.getStatus() == null ||
                task.getStatus().isBlank()) {

            task.setStatus("PENDING");
        }

        // Status Validation
        if (!List.of("PENDING", "IN_PROGRESS", "COMPLETED")
                .contains(task.getStatus())) {

            throw new IllegalArgumentException(
                    "Invalid task status");
        }

        // Default Priority
        if (task.getPriority() == null ||
                task.getPriority().isBlank()) {

            task.setPriority("MEDIUM");
        }

        // Priority Validation
        if (!List.of("LOW", "MEDIUM", "HIGH")
                .contains(task.getPriority())) {

            throw new IllegalArgumentException(
                    "Invalid task priority");
        }
    }
}
