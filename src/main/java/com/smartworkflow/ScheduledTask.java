package com.smartworkflow;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class ScheduledTask {

    private final TaskHistoryRepository repository;

    public ScheduledTask(TaskHistoryRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedRateString = "${workflow.task.interval:10000}")
    public void runTask() {

        TaskHistory history = new TaskHistory(
                "SmartWorkflow Scheduled Task",
                LocalDateTime.now()
        );

        repository.save(history);

        System.out.println("Task history saved successfully!");
    }
}