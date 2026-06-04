package org.example.trsp5.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.trsp5.dto.StatsResponse;
import org.example.trsp5.model.Task;
import org.example.trsp5.model.User;
import org.example.trsp5.resolver.CurrentUser;
import org.example.trsp5.storage.TaskStorage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@Tag(name = "admin", description = "Admin operations")
public class AdminController {

    private final TaskStorage storage;

    public AdminController(TaskStorage storage) {
        this.storage = storage;
    }

    @GetMapping("/stats")
    public StatsResponse getStats(@CurrentUser User user) {
        Map<String, Long> byStatus = storage.countByStatus();
        return new StatsResponse(storage.size(), byStatus);
    }

    @DeleteMapping("/tasks/{task_id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnyTask(@CurrentUser User user, @PathVariable("task_id") int taskId) {
        Task task = storage.getById(taskId);
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        storage.delete(taskId);
    }
}
