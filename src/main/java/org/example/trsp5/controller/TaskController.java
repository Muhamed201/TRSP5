package org.example.trsp5.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.trsp5.dto.StatusUpdateRequest;
import org.example.trsp5.dto.TaskCreateRequest;
import org.example.trsp5.dto.TaskResponse;
import org.example.trsp5.model.Task;
import org.example.trsp5.model.User;
import org.example.trsp5.resolver.CurrentUser;
import org.example.trsp5.storage.TaskStorage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@Tag(name = "tasks", description = "Task management")
public class TaskController {

    private final TaskStorage storage;

    public TaskController(TaskStorage storage) {
        this.storage = storage;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@CurrentUser User user,
                                                   @Valid @RequestBody TaskCreateRequest request) {
        Task task = storage.create(
                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                request.getPriority(),
                user.getId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(task));
    }

    @GetMapping
    public List<TaskResponse> getTasks(@CurrentUser User user,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(name = "min_priority", required = false) Integer minPriority) {
        return storage.getByOwner(user.getId(), status, minPriority).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{task_id}")
    public TaskResponse getTask(@CurrentUser User user, @PathVariable("task_id") int taskId) {
        Task task = storage.getById(taskId);
        if (task == null || task.getOwnerId() != user.getId()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        return toResponse(task);
    }

    @PatchMapping("/{task_id}/status")
    public TaskResponse updateStatus(@CurrentUser User user,
                                     @PathVariable("task_id") int taskId,
                                     @Valid @RequestBody StatusUpdateRequest request) {
        Task task = storage.getById(taskId);
        if (task == null || task.getOwnerId() != user.getId()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        storage.updateStatus(taskId, request.getStatus());
        return toResponse(storage.getById(taskId));
    }

    @DeleteMapping("/{task_id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@CurrentUser User user, @PathVariable("task_id") int taskId) {
        Task task = storage.getById(taskId);
        if (task == null || task.getOwnerId() != user.getId()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        storage.delete(taskId);
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getOwnerId()
        );
    }
}
