package org.example.trsp5.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class StatsResponse {

    @JsonProperty("total_tasks")
    private int totalTasks;

    @JsonProperty("by_status")
    private Map<String, Long> byStatus;

    public StatsResponse() {
    }

    public StatsResponse(int totalTasks, Map<String, Long> byStatus) {
        this.totalTasks = totalTasks;
        this.byStatus = byStatus;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(int totalTasks) {
        this.totalTasks = totalTasks;
    }

    public Map<String, Long> getByStatus() {
        return byStatus;
    }

    public void setByStatus(Map<String, Long> byStatus) {
        this.byStatus = byStatus;
    }
}
