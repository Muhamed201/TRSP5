package org.example.trsp5.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class WsOutgoingMessage {

    private String type;

    @JsonProperty("room_id")
    private String roomId;

    private String username;
    private String text;
    private String detail;

    public WsOutgoingMessage() {
    }

    public static WsOutgoingMessage message(String roomId, String username, String text) {
        WsOutgoingMessage msg = new WsOutgoingMessage();
        msg.setType("message");
        msg.setRoomId(roomId);
        msg.setUsername(username);
        msg.setText(text);
        return msg;
    }

    public static WsOutgoingMessage error(String detail) {
        WsOutgoingMessage msg = new WsOutgoingMessage();
        msg.setType("error");
        msg.setDetail(detail);
        return msg;
    }

    public static WsOutgoingMessage joined(String roomId, String username) {
        WsOutgoingMessage msg = new WsOutgoingMessage();
        msg.setType("joined");
        msg.setRoomId(roomId);
        msg.setUsername(username);
        return msg;
    }

    public static WsOutgoingMessage left(String roomId, String username) {
        WsOutgoingMessage msg = new WsOutgoingMessage();
        msg.setType("left");
        msg.setRoomId(roomId);
        msg.setUsername(username);
        return msg;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }
}
