
package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Task;
import com.example.demo.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // 1. Add Task
    @PostMapping
    public ResponseEntity<Map<String, String>> addTask(
            @RequestBody Task task) {

        String message = taskService.addTask(task);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", message));
    }

    // 2. Get All Tasks
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {

        return ResponseEntity.ok(
                taskService.getAllTasks());
    }

    // 3. Get Task By ID
    @GetMapping("/{taskId}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable int taskId) {

        return ResponseEntity.ok(
                taskService.getTaskById(taskId));
    }

    // 4. Update Task
    @PutMapping("/{taskId}")
    public ResponseEntity<Map<String, String>> updateTask(
            @PathVariable int taskId,
            @RequestBody Task task) {

        String message = taskService.updateTask(taskId, task);

        return ResponseEntity.ok(
                Map.of("message", message));
    }

    // 5. Delete Task
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Map<String, String>> deleteTask(
            @PathVariable int taskId) {

        String message = taskService.deleteTask(taskId);

        return ResponseEntity.ok(
                Map.of("message", message));
    }

    // 6. Search Task By Title
    @GetMapping("/search")
    public ResponseEntity<List<Task>> searchTasks(
            @RequestParam String title) {

        return ResponseEntity.ok(
                taskService.searchTasks(title));
    }

    // 7. Filter Tasks By Status and Priority
    // Also supports combined title search
    @GetMapping("/filter")
    public ResponseEntity<List<Task>> filterTasks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {

        return ResponseEntity.ok(
                taskService.filterTasks(title, status, priority));
    }
}
