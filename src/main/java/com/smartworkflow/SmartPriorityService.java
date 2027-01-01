
package com.smartworkflow;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class SmartPriorityService {

    public String calculatePriority(Task task) {

        // Completed tasks do not need a new priority.
        if ("DONE".equalsIgnoreCase(task.getStatus())) {
            return task.getPriority();
        }

        // Tasks without a due date retain their existing priority.
        if (task.getDueDate() == null) {
            return task.getPriority();
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = task.getDueDate();

        long daysRemaining =
                ChronoUnit.DAYS.between(today, dueDate);

        // Overdue tasks receive HIGH priority.
        if (daysRemaining < 0) {
            return "HIGH";
        }

        // Tasks due today or tomorrow receive HIGH priority.
        if (daysRemaining <= 1) {
            return "HIGH";
        }

        // Tasks due within 3 days receive HIGH priority.
        if (daysRemaining <= 3) {
            return "HIGH";
        }

        // Tasks due within 7 days receive MEDIUM priority.
        if (daysRemaining <= 7) {
            return "MEDIUM";
        }

        // Tasks with more time receive LOW priority.
        return "LOW";
    }
}
