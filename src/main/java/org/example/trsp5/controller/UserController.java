package org.example.trsp5.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.trsp5.dto.UserResponse;
import org.example.trsp5.model.User;
import org.example.trsp5.resolver.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@Tag(name = "users", description = "User information")
public class UserController {

    @GetMapping("/me")
    public UserResponse getCurrentUser(@CurrentUser User user) {
        return new UserResponse(user.getId(), user.getRole());
    }

    @GetMapping("/{user_id}")
    public UserResponse getUser(@CurrentUser User user, @PathVariable("user_id") int userId) {
        return new UserResponse(userId, "user");
    }
}
