package org.example.trsp5.storage;

import org.example.trsp5.model.Task;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
public class TaskStorage {

    private final Map<Integer, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger(0);

    public Task create(String title, String description, String status, int priority, int ownerId) {
        int id = idCounter.incrementAndGet();
        Task task = new Task(id, title, description, status, priority, ownerId);
        tasks.put(id, task);
        return task;
    }

    public Task getById(int id) {
        return tasks.get(id);
    }

    public List<Task> getByOwner(int ownerId, String status, Integer minPriority) {
        return tasks.values().stream()
                .filter(t -> t.getOwnerId() == ownerId)
                .filter(t -> status == null || t.getStatus().equals(status))
                .filter(t -> minPriority == null || t.getPriority() >= minPriority)
                .collect(Collectors.toList());
    }

    public boolean updateStatus(int id, String status) {
        Task task = tasks.get(id);
        if (task == null) {
            return false;
        }
        task.setStatus(status);
        return true;
    }

    public boolean delete(int id) {
        return tasks.remove(id) != null;
    }

    public void clear() {
        tasks.clear();
        idCounter.set(0);
    }

    public List<Task> getAll() {
        return new ArrayList<>(tasks.values());
    }

    public int size() {
        return tasks.size();
    }

    public Map<String, Long> countByStatus() {
        return tasks.values().stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));
    }
}
