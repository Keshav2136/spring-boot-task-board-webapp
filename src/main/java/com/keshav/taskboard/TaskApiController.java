package com.keshav.taskboard;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** JSON API over the same store, for scripts and mobile clients. */
@RestController
@RequestMapping("/api")
public class TaskApiController {

    private final TaskService service;

    public TaskApiController(TaskService service) {
        this.service = service;
    }

    @GetMapping("/tasks")
    public List<Task> list(@RequestParam(required = false) String q,
                           @RequestParam(required = false) Task.Status status,
                           @RequestParam(required = false) Task.Priority priority) {
        return service.list(q, status, priority);
    }

    @PostMapping("/tasks")
    public ResponseEntity<Task> create(@Valid @RequestBody TaskForm form) {
        Task task = service.create(form.getTitle(), form.getDescription(),
                form.getPriority(), form.getStatus(), form.getDueDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<Task> get(@PathVariable long id) {
        return service.find(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<Task> update(@PathVariable long id, @Valid @RequestBody TaskForm form) {
        return service.update(id, form.getTitle(), form.getDescription(),
                        form.getPriority(), form.getStatus(), form.getDueDate())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return service.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/stats")
    public TaskService.Stats stats() {
        return service.stats();
    }
}
