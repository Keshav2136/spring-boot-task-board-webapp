package com.keshav.taskboard;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Server-rendered web pages (Spring MVC + Thymeleaf).
 * This is the browser UI; TaskApiController exposes the same data as JSON.
 */
@Controller
public class TaskWebController {

    private final TaskService service;

    public TaskWebController(TaskService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("stats", service.stats());
        model.addAttribute("tasks", service.list(null, null, null).stream().limit(5).toList());
        return "dashboard";
    }

    @GetMapping("/tasks")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Task.Status status,
                       @RequestParam(required = false) Task.Priority priority,
                       Model model) {
        model.addAttribute("tasks", service.list(q, status, priority));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("status", status);
        model.addAttribute("priority", priority);
        model.addAttribute("statuses", Task.Status.values());
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("stats", service.stats());
        return "tasks/list";
    }

    @GetMapping("/tasks/new")
    public String newForm(Model model) {
        model.addAttribute("form", new TaskForm());
        addEnums(model);
        return "tasks/form";
    }

    @PostMapping("/tasks")
    public String create(@Valid @ModelAttribute("form") TaskForm form,
                         BindingResult result, Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            addEnums(model);
            return "tasks/form";
        }
        Task task = service.create(form.getTitle(), form.getDescription(),
                form.getPriority(), form.getStatus(), form.getDueDate());
        redirect.addFlashAttribute("message", "Task created: " + task.getTitle());
        return "redirect:/tasks/" + task.getId();
    }

    @GetMapping("/tasks/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("task", findOr404(id));
        return "tasks/detail";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        Task task = findOr404(id);
        model.addAttribute("task", task);
        model.addAttribute("form", TaskForm.from(task));
        addEnums(model);
        return "tasks/form";
    }

    @PostMapping("/tasks/{id}/edit")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute("form") TaskForm form,
                         BindingResult result, Model model,
                         RedirectAttributes redirect) {
        Task existing = findOr404(id);
        if (result.hasErrors()) {
            model.addAttribute("task", existing);
            addEnums(model);
            return "tasks/form";
        }
        service.update(id, form.getTitle(), form.getDescription(),
                form.getPriority(), form.getStatus(), form.getDueDate());
        redirect.addFlashAttribute("message", "Task updated.");
        return "redirect:/tasks/" + id;
    }

    @PostMapping("/tasks/{id}/toggle")
    public String toggle(@PathVariable long id) {
        findOr404(id);
        service.toggleDone(id);
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        findOr404(id);
        service.delete(id);
        redirect.addFlashAttribute("message", "Task deleted.");
        return "redirect:/tasks";
    }

    private Task findOr404(long id) {
        return service.find(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No task " + id));
    }

    private void addEnums(Model model) {
        model.addAttribute("statuses", Task.Status.values());
        model.addAttribute("priorities", Task.Priority.values());
    }
}
