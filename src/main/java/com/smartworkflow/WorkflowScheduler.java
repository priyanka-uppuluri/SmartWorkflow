
package com.smartworkflow;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WorkflowScheduler {

    private final UserRepository userRepository;
    private final WorkflowAutomationService automationService;

    public WorkflowScheduler(
            UserRepository userRepository,
            WorkflowAutomationService automationService) {

        this.userRepository = userRepository;
        this.automationService = automationService;
    }

    @Scheduled(fixedRate = 60000)
    public void automaticallyUpdateOverdueTasks() {

        List<User> users = userRepository.findAll();

        for (User user : users) {

            Long userId = user.getId();

            int updatedCount =
                    automationService.updateOverdueTasks(userId);

            if (updatedCount > 0) {
                System.out.println(
                        updatedCount +
                        " overdue task(s) updated for user " + userId
                );
            }

            automationService.executeActiveRules(userId);
        }
    }
}
