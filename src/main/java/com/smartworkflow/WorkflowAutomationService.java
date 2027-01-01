
package com.smartworkflow;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkflowAutomationService {

    private final TaskRepository taskRepository;
    private final WorkflowRuleRepository workflowRuleRepository;

    public WorkflowAutomationService(
            TaskRepository taskRepository,
            WorkflowRuleRepository workflowRuleRepository) {

        this.taskRepository = taskRepository;
        this.workflowRuleRepository = workflowRuleRepository;
    }

    @Transactional
    public int updateOverdueTasks(Long userId) {

        List<Task> tasks =
                taskRepository.findByProject_User_Id(userId);

        int updatedCount = 0;

        for (Task task : tasks) {

            if ("DONE".equalsIgnoreCase(task.getStatus())) {
                continue;
            }

            if (task.getDueDate() == null) {
                continue;
            }

            if (task.getDueDate().isBefore(LocalDate.now())
                    && !"OVERDUE".equalsIgnoreCase(task.getStatus())) {

                task.setStatus("OVERDUE");
                taskRepository.save(task);
                updatedCount++;
            }
        }

        return updatedCount;
    }

    public long getOverdueTaskCount(Long userId) {

        return taskRepository.findByProject_User_Id(userId)
                .stream()
                .filter(task ->
                        "OVERDUE".equalsIgnoreCase(task.getStatus()))
                .count();
    }

    // EXECUTE ACTIVE WORKFLOW RULES
    @Transactional
    public void executeActiveRules(Long userId) {

        List<Task> tasks =
                taskRepository.findByProject_User_Id(userId);

        List<WorkflowRule> rules =
                workflowRuleRepository.findByUserId(userId);

        for (WorkflowRule rule : rules) {

            if (!rule.isActive()) {
                continue;
            }

            for (Task task : tasks) {

                boolean triggerMatched = false;

                if ("TASK_OVERDUE".equalsIgnoreCase(
                        rule.getTriggerType())) {

                    triggerMatched =
                            "OVERDUE".equalsIgnoreCase(task.getStatus());
                }

                if ("TASK_COMPLETED".equalsIgnoreCase(
                        rule.getTriggerType())) {

                    triggerMatched =
                            "DONE".equalsIgnoreCase(task.getStatus());
                }

                if (!triggerMatched) {
                    continue;
                }

                String action = rule.getActionType();
                String value = rule.getActionValue();

                if ("UPDATE_STATUS".equalsIgnoreCase(action)
                        && value != null
                        && !value.trim().isEmpty()) {

                    task.setStatus(value.toUpperCase());
                    taskRepository.save(task);
                }

                else if ("CHANGE_PRIORITY".equalsIgnoreCase(action)
                        && value != null
                        && !value.trim().isEmpty()) {

                    task.setPriority(value.toUpperCase());
                    taskRepository.save(task);
                }

                else if ("SEND_NOTIFICATION".equalsIgnoreCase(action)) {

                    System.out.println(
                            "Workflow notification: Rule '" +
                            rule.getRuleName() +
                            "' matched task '" +
                            task.getTitle() + "'"
                    );
                }
            }
        }
    }
}
