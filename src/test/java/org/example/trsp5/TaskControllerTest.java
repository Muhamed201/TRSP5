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
class TaskControllerTest {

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

    // 1. Успешное создание задачи
    @Test
    void createTask_success() throws Exception {
        Map<String, Object> body = Map.of(
                "title", "Подготовить тесты",
                "description", "Написать интеграционные тесты",
                "status", "todo",
                "priority", 4
        );

        mockMvc.perform(post("/tasks")
                        .header("X-User-Id", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Подготовить тесты"))
                .andExpect(jsonPath("$.description").value("Написать интеграционные тесты"))
                .andExpect(jsonPath("$.status").value("todo"))
                .andExpect(jsonPath("$.priority").value(4))
                .andExpect(jsonPath("$.owner_id").value(10));
    }

    // 2. Ошибка 422, если title короче 3 символов
    @Test
    void createTask_titleTooShort_returns422() throws Exception {
        Map<String, Object> body = Map.of(
                "title", "ab",
                "status", "todo",
                "priority", 3
        );

        mockMvc.perform(post("/tasks")
                        .header("X-User-Id", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnprocessableEntity());
    }

    // 3. Ошибка 401, если нет заголовка X-User-Id
    @Test
    void createTask_noUserIdHeader_returns401() throws Exception {
        Map<String, Object> body = Map.of(
                "title", "Some task",
                "status", "todo",
                "priority", 3
        );

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }

    // 4. Пользователь видит только свои задачи
    @Test
    void getTasks_userSeesOnlyOwnTasks() throws Exception {
        // Пользователь 10 создаёт задачу
        Map<String, Object> body = Map.of(
                "title", "Task of user 10",
                "status", "todo",
                "priority", 3
        );
        mockMvc.perform(post("/tasks")
                .header("X-User-Id", "10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));

        // Пользователь 20 создаёт задачу
        Map<String, Object> body2 = Map.of(
                "title", "Task of user 20",
                "status", "todo",
                "priority", 2
        );
        mockMvc.perform(post("/tasks")
                .header("X-User-Id", "20")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body2)));

        // Пользователь 10 видит только свою
        mockMvc.perform(get("/tasks")
                        .header("X-User-Id", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Task of user 10"));
    }

    // 5. Фильтрация задач по status и min_priority
    @Test
    void getTasks_filterByStatusAndPriority() throws Exception {
        // Создаём несколько задач
        createTaskViaApi("Task A", "todo", 1);
        createTaskViaApi("Task B", "in_progress", 3);
        createTaskViaApi("Task C", "todo", 5);
        createTaskViaApi("Task D", "done", 4);

        // Фильтр по статусу
        mockMvc.perform(get("/tasks")
                        .header("X-User-Id", "10")
                        .param("status", "todo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Фильтр по минимальному приоритету
        mockMvc.perform(get("/tasks")
                        .header("X-User-Id", "10")
                        .param("min_priority", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Комбинированный фильтр
        mockMvc.perform(get("/tasks")
                        .header("X-User-Id", "10")
                        .param("status", "todo")
                        .param("min_priority", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Task C"));
    }

    // 6. Успешное изменение статуса задачи
    @Test
    void updateTaskStatus_success() throws Exception {
        createTaskViaApi("My task", "todo", 3);

        mockMvc.perform(patch("/tasks/1/status")
                        .header("X-User-Id", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"done\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("done"));
    }

    // 7. Ошибка 404 при обращении к чужой или несуществующей задаче
    @Test
    void getTask_notFoundOrForeign_returns404() throws Exception {
        // Несуществующая задача
        mockMvc.perform(get("/tasks/999")
                        .header("X-User-Id", "10"))
                .andExpect(status().isNotFound());

        // Создаём задачу от пользователя 10
        createTaskViaApi("Private task", "todo", 3);

        // Пользователь 20 пытается получить чужую задачу
        mockMvc.perform(get("/tasks/1")
                        .header("X-User-Id", "20"))
                .andExpect(status().isNotFound());
    }

    // 8. Успешное удаление задачи
    @Test
    void deleteTask_success() throws Exception {
        createTaskViaApi("Task to delete", "todo", 1);

        mockMvc.perform(delete("/tasks/1")
                        .header("X-User-Id", "10"))
                .andExpect(status().isNoContent());

        // Проверяем, что задача удалена
        mockMvc.perform(get("/tasks/1")
                        .header("X-User-Id", "10"))
                .andExpect(status().isNotFound());
    }

    private void createTaskViaApi(String title, String status, int priority) throws Exception {
        Map<String, Object> body = Map.of(
                "title", title,
                "status", status,
                "priority", priority
        );
        mockMvc.perform(post("/tasks")
                .header("X-User-Id", "10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }
}
