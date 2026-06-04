package org.example.trsp5.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TaskResponse {

    private int id;
    private String title;
    private String description;
    private String status;
    private int priority;

    @JsonProperty("owner_id")
    private int ownerId;

    public TaskResponse() {
    }

    public TaskResponse(int id, String title, String description, String status, int priority, int ownerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.ownerId = ownerId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }
}
