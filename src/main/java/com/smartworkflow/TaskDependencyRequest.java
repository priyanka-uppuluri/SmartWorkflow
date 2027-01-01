
package com.smartworkflow;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class TaskDependencyRequest {

    @NotNull(message = "Dependency task ID is required")
    @Positive(message = "Dependency task ID must be positive")
    private Long dependsOnTaskId;

    public Long getDependsOnTaskId() {
        return dependsOnTaskId;
    }

    public void setDependsOnTaskId(Long dependsOnTaskId) {
        this.dependsOnTaskId = dependsOnTaskId;
    }
}
