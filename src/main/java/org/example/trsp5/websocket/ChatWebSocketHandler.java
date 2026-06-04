package org.example.trsp5.websocket;

import tools.jackson.databind.ObjectMapper;
import org.example.trsp5.dto.WsIncomingMessage;
import org.example.trsp5.dto.WsOutgoingMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final RoomManager roomManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatWebSocketHandler(RoomManager roomManager) {
        this.roomManager = roomManager;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String roomId = extractRoomId(session);
        String username = extractUsername(session);

        if (username == null || username.isBlank()) {
            session.close(new CloseStatus(1008, "Username is required"));
            return;
        }

        session.getAttributes().put("roomId", roomId);
        session.getAttributes().put("username", username);

        roomManager.connect(roomId, username, session);
        roomManager.broadcast(roomId, WsOutgoingMessage.joined(roomId, username));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String roomId = (String) session.getAttributes().get("roomId");
        String username = (String) session.getAttributes().get("username");

        WsIncomingMessage incoming = objectMapper.readValue(message.getPayload(), WsIncomingMessage.class);

        if ("message".equals(incoming.getType())) {
            if (incoming.getText() != null && incoming.getText().length() > 300) {
                roomManager.sendToSession(session, WsOutgoingMessage.error("Message is too long"));
                return;
            }
            roomManager.broadcast(roomId, WsOutgoingMessage.message(roomId, username, incoming.getText()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String roomId = (String) session.getAttributes().get("roomId");
        String username = (String) session.getAttributes().get("username");

        if (roomId != null && username != null) {
            roomManager.disconnect(roomId, username, session);
            roomManager.broadcast(roomId, WsOutgoingMessage.left(roomId, username));
        }
    }

    private String extractRoomId(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) {
            return "default";
        }
        String path = uri.getPath();
        // path is /ws/rooms/{room_id}
        String[] parts = path.split("/");
        if (parts.length >= 4) {
            return parts[3];
        }
        return "default";
    }

    private String extractUsername(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) {
            return null;
        }
        Map<String, String> queryParams = UriComponentsBuilder.fromUri(uri).build()
                .getQueryParams().toSingleValueMap();
        return queryParams.get("username");
    }
}
