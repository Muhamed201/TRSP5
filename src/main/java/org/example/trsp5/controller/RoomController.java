package org.example.trsp5.controller;

import org.example.trsp5.dto.RoomUsersResponse;
import org.example.trsp5.websocket.RoomManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RoomController {

    private final RoomManager roomManager;

    public RoomController(RoomManager roomManager) {
        this.roomManager = roomManager;
    }

    @GetMapping("/rooms/{room_id}/users")
    public RoomUsersResponse getRoomUsers(@PathVariable("room_id") String roomId) {
        List<String> users = roomManager.getUsers(roomId);
        return new RoomUsersResponse(roomId, users);
    }
}
