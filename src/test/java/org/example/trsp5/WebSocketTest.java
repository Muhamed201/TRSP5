package org.example.trsp5;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class WebSocketTest {

    @LocalServerPort
    private int port;

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String wsUrl(String roomId, String username) {
        return "ws://localhost:" + port + "/ws/rooms/" + roomId + "?username=" + username;
    }

    // 1. Подключение к комнате с корректным username
    @Test
    void connectToRoom_withValidUsername() throws Exception {
        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        WebSocketSession session = connectAndListen("test-room-1", "alice", messages);

        // Должно прийти сообщение о подключении
        String msg = messages.poll(5, TimeUnit.SECONDS);
        assertThat(msg).isNotNull();
        JsonNode node = objectMapper.readTree(msg);
        assertThat(node.get("type").asText()).isEqualTo("joined");
        assertThat(node.get("username").asText()).isEqualTo("alice");

        session.close();
    }

    // 2. Отправка сообщения и получение ответа через WebSocket
    @Test
    void sendMessage_andReceiveResponse() throws Exception {
        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        WebSocketSession session = connectAndListen("test-room-2", "bob", messages);

        // Пропускаем joined
        messages.poll(5, TimeUnit.SECONDS);

        // Отправляем сообщение
        String payload = objectMapper.writeValueAsString(
                java.util.Map.of("type", "message", "text", "Hello everyone")
        );
        session.sendMessage(new TextMessage(payload));

        String msg = messages.poll(5, TimeUnit.SECONDS);
        assertThat(msg).isNotNull();
        JsonNode node = objectMapper.readTree(msg);
        assertThat(node.get("type").asText()).isEqualTo("message");
        assertThat(node.get("username").asText()).isEqualTo("bob");
        assertThat(node.get("text").asText()).isEqualTo("Hello everyone");
        assertThat(node.get("room_id").asText()).isEqualTo("test-room-2");

        session.close();
    }

    // 3. Два клиента в одной комнате получают одно и то же сообщение
    @Test
    void twoClients_sameRoom_receiveSameMessage() throws Exception {
        BlockingQueue<String> messagesAlice = new LinkedBlockingQueue<>();
        BlockingQueue<String> messagesBob = new LinkedBlockingQueue<>();

        WebSocketSession sessionAlice = connectAndListen("test-room-3", "alice", messagesAlice);
        // Пропускаем joined alice (alice видит)
        messagesAlice.poll(5, TimeUnit.SECONDS);

        WebSocketSession sessionBob = connectAndListen("test-room-3", "bob", messagesBob);
        // Пропускаем joined bob для обоих
        messagesBob.poll(5, TimeUnit.SECONDS); // bob видит joined bob
        messagesAlice.poll(5, TimeUnit.SECONDS); // alice видит joined bob

        // Bob отправляет сообщение
        String payload = objectMapper.writeValueAsString(
                java.util.Map.of("type", "message", "text", "Hi all")
        );
        sessionBob.sendMessage(new TextMessage(payload));

        // Оба получают
        String msgAlice = messagesAlice.poll(5, TimeUnit.SECONDS);
        String msgBob = messagesBob.poll(5, TimeUnit.SECONDS);

        assertThat(msgAlice).isNotNull();
        assertThat(msgBob).isNotNull();

        JsonNode nodeAlice = objectMapper.readTree(msgAlice);
        JsonNode nodeBob = objectMapper.readTree(msgBob);

        assertThat(nodeAlice.get("text").asText()).isEqualTo("Hi all");
        assertThat(nodeBob.get("text").asText()).isEqualTo("Hi all");

        sessionAlice.close();
        sessionBob.close();
    }

    // 4. Пользователи из разных комнат не получают чужие сообщения
    @Test
    void differentRooms_dontReceiveMessages() throws Exception {
        BlockingQueue<String> messagesRoom1 = new LinkedBlockingQueue<>();
        BlockingQueue<String> messagesRoom2 = new LinkedBlockingQueue<>();

        WebSocketSession session1 = connectAndListen("room-a", "alice", messagesRoom1);
        WebSocketSession session2 = connectAndListen("room-b", "bob", messagesRoom2);

        // Пропускаем joined
        messagesRoom1.poll(5, TimeUnit.SECONDS);
        messagesRoom2.poll(5, TimeUnit.SECONDS);

        // Alice отправляет в room-a
        String payload = objectMapper.writeValueAsString(
                java.util.Map.of("type", "message", "text", "Secret message")
        );
        session1.sendMessage(new TextMessage(payload));

        // Alice получает своё сообщение
        String msg1 = messagesRoom1.poll(5, TimeUnit.SECONDS);
        assertThat(msg1).isNotNull();

        // Bob НЕ получает (ждём немного и проверяем что очередь пуста)
        String msg2 = messagesRoom2.poll(1, TimeUnit.SECONDS);
        assertThat(msg2).isNull();

        session1.close();
        session2.close();
    }

    // 5. Слишком длинное сообщение возвращает событие error
    @Test
    void tooLongMessage_returnsError() throws Exception {
        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        WebSocketSession session = connectAndListen("test-room-5", "charlie", messages);

        // Пропускаем joined
        messages.poll(5, TimeUnit.SECONDS);

        // Отправляем длинное сообщение (>300 символов)
        String longText = "A".repeat(301);
        String payload = objectMapper.writeValueAsString(
                java.util.Map.of("type", "message", "text", longText)
        );
        session.sendMessage(new TextMessage(payload));

        String msg = messages.poll(5, TimeUnit.SECONDS);
        assertThat(msg).isNotNull();
        JsonNode node = objectMapper.readTree(msg);
        assertThat(node.get("type").asText()).isEqualTo("error");
        assertThat(node.get("detail").asText()).isEqualTo("Message is too long");

        session.close();
    }

    // 6. После отключения пользователя маршрут /rooms/{room_id}/users не возвращает его
    @Test
    void afterDisconnect_userNotInRoomList() throws Exception {
        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        WebSocketSession session = connectAndListen("test-room-6", "dave", messages);

        // Ждём подключения
        messages.poll(5, TimeUnit.SECONDS);

        // Проверяем, что dave в списке
        mockMvc.perform(get("/rooms/test-room-6/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.room_id").value("test-room-6"))
                .andExpect(jsonPath("$.users", org.hamcrest.Matchers.hasItem("dave")));

        // Отключаемся
        session.close();
        Thread.sleep(500); // даём время на обработку отключения

        // Проверяем, что dave НЕ в списке
        mockMvc.perform(get("/rooms/test-room-6/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users", org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("dave"))));
    }

    private WebSocketSession connectAndListen(String roomId, String username, BlockingQueue<String> messages) throws Exception {
        StandardWebSocketClient client = new StandardWebSocketClient();
        return client.execute(new TextWebSocketHandler() {
            @Override
            protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                messages.add(message.getPayload());
            }
        }, new WebSocketHttpHeaders(), URI.create(wsUrl(roomId, username))).get(5, TimeUnit.SECONDS);
    }
}
