package com.keshav.taskboard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskBoardWebTest {

    @Autowired
    MockMvc mvc;

    @Test
    void dashboardRendersHtmlWithSeededTasks() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Dashboard")))
                .andExpect(content().string(containsString("Revise Business Economics notes")));
    }

    @Test
    void taskListPageRendersAndFilters() throws Exception {
        mvc.perform(get("/tasks").param("q", "GitHub"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Push projects to GitHub")))
                .andExpect(content().string(containsString("Filter")));
    }

    @Test
    void createTaskThroughWebFormRedirectsToDetailPage() throws Exception {
        mvc.perform(post("/tasks")
                        .param("title", "Write web app README")
                        .param("description", "Run instructions and screenshots section")
                        .param("priority", "HIGH")
                        .param("status", "TODO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tasks/*"));
        mvc.perform(get("/tasks").param("q", "Write web app README"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Write web app README")));
    }

    @Test
    void blankTitleShowsValidationErrorOnForm() throws Exception {
        mvc.perform(post("/tasks").param("title", "  "))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Title is required")));
    }

    @Test
    void unknownTaskIs404() throws Exception {
        mvc.perform(get("/tasks/999999")).andExpect(status().isNotFound());
    }

    @Test
    void jsonApiStillWorksAlongsideUi() throws Exception {
        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").exists());
        mvc.perform(get("/healthz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }
}
