package org.example.trsp5.websocket;

import tools.jackson.databind.ObjectMapper;
import org.example.trsp5.dto.WsOutgoingMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RoomManager {

    private final Map<String, Map<String, WebSocketSession>> rooms = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void connect(String roomId, String username, WebSocketSession session) {
        rooms.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>()).put(username, session);
    }

    public void disconnect(String roomId, String username, WebSocketSession session) {
        Map<String, WebSocketSession> room = rooms.get(roomId);
        if (room != null) {
            room.remove(username);
            if (room.isEmpty()) {
                rooms.remove(roomId);
            }
        }
    }

    public void broadcast(String roomId, WsOutgoingMessage payload) {
        Map<String, WebSocketSession> room = rooms.get(roomId);
        if (room == null) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(payload);
            TextMessage textMessage = new TextMessage(json);
            for (WebSocketSession session : room.values()) {
                if (session.isOpen()) {
                    synchronized (session) {
                        session.sendMessage(textMessage);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to broadcast message", e);
        }
    }

    public void sendToSession(WebSocketSession session, WsOutgoingMessage payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to send message", e);
        }
    }

    public List<String> getUsers(String roomId) {
        Map<String, WebSocketSession> room = rooms.get(roomId);
        if (room == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(room.keySet());
    }
}
