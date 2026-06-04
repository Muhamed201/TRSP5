package org.example.trsp5;

import tools.jackson.databind.ObjectMapper;
import org.example.trsp5.storage.TaskStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DependenciesAndRoutingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskStorage storage;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        storage.clear();
    }

    // 1. /users/me возвращает текущего пользователя
    @Test
    void usersMe_returnsCurrentUser() throws Exception {
        mockMvc.perform(get("/users/me")
                        .header("X-User-Id", "10")
                        .header("X-User-Role", "user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.role").value("user"));
    }

    // 2. Пользователь без заголовка X-User-Id получает 401
    @Test
    void usersMe_noUserIdHeader_returns401() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }

    // 3. Обычный пользователь получает 403 при обращении к /admin/stats
    @Test
    void adminStats_regularUser_returns403() throws Exception {
        mockMvc.perform(get("/admin/stats")
                        .header("X-User-Id", "10")
                        .header("X-User-Role", "user"))
                .andExpect(status().isForbidden());
    }

    // 4. Администратор получает статистику по всем задачам
    @Test
    void adminStats_admin_returnsStats() throws Exception {
        // Создаём задачи от разных пользователей
        createTaskAs(10, "Task 1", "todo", 1);
        createTaskAs(20, "Task 2", "todo", 2);
        createTaskAs(10, "Task 3", "in_progress", 3);
        createTaskAs(20, "Task 4", "done", 4);
        createTaskAs(10, "Task 5", "done", 5);

        mockMvc.perform(get("/admin/stats")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_tasks").value(5))
                .andExpect(jsonPath("$.by_status.todo").value(2))
                .andExpect(jsonPath("$.by_status.in_progress").value(1))
                .andExpect(jsonPath("$.by_status.done").value(2));
    }

    // 5. Обычный пользователь не может удалить чужую задачу через /tasks/{task_id}
    @Test
    void deleteTask_regularUser_cannotDeleteOthersTask() throws Exception {
        createTaskAs(10, "Task of user 10", "todo", 1);

        mockMvc.perform(delete("/tasks/1")
                        .header("X-User-Id", "20"))
                .andExpect(status().isNotFound());
    }

    // 6. Администратор может удалить чужую задачу через /admin/tasks/{task_id}
    @Test
    void adminDeleteTask_canDeleteAnyTask() throws Exception {
        createTaskAs(10, "Task of user 10", "todo", 1);

        mockMvc.perform(delete("/admin/tasks/1")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "admin"))
                .andExpect(status().isNoContent());

        // Проверяем что задача удалена
        mockMvc.perform(get("/tasks/1")
                        .header("X-User-Id", "10"))
                .andExpect(status().isNotFound());
    }

    // 7. Swagger UI маршруты сгруппированы по тегам
    @Test
    void openApiSpec_hasCorrectTags() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags[*].name", hasItems("tasks", "users", "admin")));
    }

    private void createTaskAs(int userId, String title, String status, int priority) throws Exception {
        Map<String, Object> body = Map.of(
                "title", title,
                "status", status,
                "priority", priority
        );
        mockMvc.perform(post("/tasks")
                .header("X-User-Id", String.valueOf(userId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }
}
