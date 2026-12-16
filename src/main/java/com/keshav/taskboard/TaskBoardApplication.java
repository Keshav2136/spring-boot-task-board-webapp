package com.keshav.taskboard;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TaskBoardApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskBoardApplication.class, args);
    }

    @Bean
    CommandLineRunner seedDemoTasks(TaskService service) {
        return args -> service.seedIfEmpty();
    }
}
