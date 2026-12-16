package com.keshav.taskboard;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Business logic over the JPA repository. Tasks persist in the database. */
@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /** Insert demo tasks once, only when the database is empty. */
    public void seedIfEmpty() {
        if (repository.count() > 0) {
            return;
        }
        create("Revise Business Economics notes", "Market structures: perfect competition and monopoly diagrams.",
                Task.Priority.HIGH, Task.Status.IN_PROGRESS, LocalDate.now().plusDays(2));
        create("Push projects to GitHub", "Add READMEs with run instructions for every repository.",
                Task.Priority.MEDIUM, Task.Status.TODO, LocalDate.now().plusDays(5));
        create("Practice DSA in Java", "Trees and graphs, 5 problems.",
                Task.Priority.MEDIUM, Task.Status.TODO, null);
        create("Set up password manager", "Move saved logins into the vault.",
                Task.Priority.LOW, Task.Status.DONE, null);
    }

    @Transactional(readOnly = true)
    public List<Task> list(String query, Task.Status status, Task.Priority priority) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return repository.findAll().stream()
                .filter(t -> q.isEmpty()
                        || t.getTitle().toLowerCase().contains(q)
                        || (t.getDescription() != null && t.getDescription().toLowerCase().contains(q)))
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> priority == null || t.getPriority() == priority)
                .sorted(Comparator
                        .comparing((Task t) -> t.getStatus() == Task.Status.DONE)
                        .thenComparing(Task::getPriority, Comparator.reverseOrder())
                        .thenComparing(t -> t.getDueDate() == null ? LocalDate.MAX : t.getDueDate())
                        .thenComparing(Task::getId))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<Task> find(long id) {
        return repository.findById(id);
    }

    public Task create(String title, String description, Task.Priority priority,
                       Task.Status status, LocalDate dueDate) {
        Task task = new Task(title.trim(), blankToNull(description),
                priority == null ? Task.Priority.MEDIUM : priority,
                status == null ? Task.Status.TODO : status,
                dueDate);
        return repository.save(task);
    }

    public Optional<Task> update(long id, String title, String description, Task.Priority priority,
                                 Task.Status status, LocalDate dueDate) {
        return repository.findById(id).map(task -> {
            task.setTitle(title.trim());
            task.setDescription(blankToNull(description));
            if (priority != null) task.setPriority(priority);
            if (status != null) task.setStatus(status);
            task.setDueDate(dueDate);
            task.touch();
            return repository.save(task);
        });
    }

    /** Flip DONE back to TODO, and anything else to DONE. */
    public Optional<Task> toggleDone(long id) {
        return repository.findById(id).map(task -> {
            task.setStatus(task.getStatus() == Task.Status.DONE
                    ? Task.Status.TODO : Task.Status.DONE);
            task.touch();
            return repository.save(task);
        });
    }

    public boolean delete(long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public Stats stats() {
        long total = repository.count();
        long done = repository.countByStatus(Task.Status.DONE);
        long inProgress = repository.countByStatus(Task.Status.IN_PROGRESS);
        long overdue = repository.findAll().stream().filter(Task::isOverdue).count();
        return new Stats(total, total - done, inProgress, done, overdue);
    }

    public record Stats(long total, long open, long inProgress, long done, long overdue) {
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
