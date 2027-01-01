
package com.smartworkflow;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "task_history")
public class TaskHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String taskName;

    private LocalDateTime executedAt;

    public TaskHistory() {
    }

    public TaskHistory(String taskName, LocalDateTime executedAt) {
        this.taskName = taskName;
        this.executedAt = executedAt;
    }

    public Long getId() {
        return id;
    }

    public String getTaskName() {
        return taskName;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }
}
