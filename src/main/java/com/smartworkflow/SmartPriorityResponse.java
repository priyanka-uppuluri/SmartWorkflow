
package com.smartworkflow;

public class SmartPriorityResponse {

    private Long taskId;
    private String taskTitle;
    private String originalPriority;
    private String suggestedPriority;

    public SmartPriorityResponse(
            Long taskId,
            String taskTitle,
            String originalPriority,
            String suggestedPriority) {

        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.originalPriority = originalPriority;
        this.suggestedPriority = suggestedPriority;
    }

    public Long getTaskId() {
        return taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public String getOriginalPriority() {
        return originalPriority;
    }

    public String getSuggestedPriority() {
        return suggestedPriority;
    }
}
