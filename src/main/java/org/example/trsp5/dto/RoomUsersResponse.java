package org.example.trsp5.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class RoomUsersResponse {

    @JsonProperty("room_id")
    private String roomId;

    private List<String> users;

    public RoomUsersResponse() {
    }

    public RoomUsersResponse(String roomId, List<String> users) {
        this.roomId = roomId;
        this.users = users;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public List<String> getUsers() {
        return users;
    }

    public void setUsers(List<String> users) {
        this.users = users;
    }
}
