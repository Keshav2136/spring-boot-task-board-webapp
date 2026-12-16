package com.keshav.taskboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Form-backing object for the create and edit pages. */
public class TaskForm {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must be 120 characters or less")
    private String title;

    @Size(max = 1000, message = "Description must be 1000 characters or less")
    private String description;

    private Task.Priority priority = Task.Priority.MEDIUM;
    private Task.Status status = Task.Status.TODO;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    public TaskForm() {
    }

    public static TaskForm from(Task task) {
        TaskForm form = new TaskForm();
        form.title = task.getTitle();
        form.description = task.getDescription();
        form.priority = task.getPriority();
        form.status = task.getStatus();
        form.dueDate = task.getDueDate();
        return form;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Task.Priority getPriority() { return priority; }
    public void setPriority(Task.Priority priority) { this.priority = priority; }
    public Task.Status getStatus() { return status; }
    public void setStatus(Task.Status status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
