package com.keshav.taskboard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class TaskServiceTest {

    @Autowired
    TaskService service;

    @Test
    void createToggleAndDeletePersistThroughRepository() {
        Task task = service.create("  Ship it  ", null, Task.Priority.HIGH, Task.Status.TODO, null);
        assertEquals("Ship it", task.getTitle());
        assertTrue(task.getId() != null && task.getId() > 0);
        assertEquals(Task.Status.DONE, service.toggleDone(task.getId()).orElseThrow().getStatus());
        assertEquals(Task.Status.TODO, service.toggleDone(task.getId()).orElseThrow().getStatus());
        assertTrue(service.delete(task.getId()));
        assertTrue(service.find(task.getId()).isEmpty());
    }

    @Test
    void overdueCountsOnlyOpenPastDueTasks() {
        long before = service.stats().overdue();
        service.create("Late", null, Task.Priority.LOW, Task.Status.TODO, LocalDate.now().minusDays(1));
        service.create("Late but done", null, Task.Priority.LOW, Task.Status.DONE, LocalDate.now().minusDays(1));
        assertEquals(before + 1, service.stats().overdue());
    }
}
