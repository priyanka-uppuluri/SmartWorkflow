package com.smartworkflow;

public class AnalyticsResponse {

    private long totalProjects;
    private long totalTasks;
    private long completedTasks;
    private long pendingTasks;
    private long overdueTasks;
    private long highPriorityTasks;
    private long mediumPriorityTasks;
    private long lowPriorityTasks;

    public AnalyticsResponse(
            long totalProjects,
            long totalTasks,
            long completedTasks,
            long pendingTasks,
            long overdueTasks,
            long highPriorityTasks,
            long mediumPriorityTasks,
            long lowPriorityTasks) {

        this.totalProjects = totalProjects;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
        this.overdueTasks = overdueTasks;
        this.highPriorityTasks = highPriorityTasks;
        this.mediumPriorityTasks = mediumPriorityTasks;
        this.lowPriorityTasks = lowPriorityTasks;
    }

    public long getTotalProjects() {
        return totalProjects;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public long getOverdueTasks() {
        return overdueTasks;
    }

    public long getHighPriorityTasks() {
        return highPriorityTasks;
    }

    public long getMediumPriorityTasks() {
        return mediumPriorityTasks;
    }

    public long getLowPriorityTasks() {
        return lowPriorityTasks;
    }
}