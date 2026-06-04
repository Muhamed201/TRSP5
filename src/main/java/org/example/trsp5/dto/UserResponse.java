package org.example.trsp5.dto;

public class UserResponse {

    private int id;
    private String role;

    public UserResponse() {
    }

    public UserResponse(int id, String role) {
        this.id = id;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
