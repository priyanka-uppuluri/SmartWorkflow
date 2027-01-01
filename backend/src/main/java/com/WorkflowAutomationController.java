
package com.smartworkflow;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowAutomationController {

    private final WorkflowAutomationService workflowAutomationService;
    private final UserRepository userRepository;

    public WorkflowAutomationController(
            WorkflowAutomationService workflowAutomationService,
            UserRepository userRepository) {

        this.workflowAutomationService = workflowAutomationService;
        this.userRepository = userRepository;
    }

    // UPDATE CURRENT USER'S OVERDUE TASKS
    @PostMapping("/update-overdue")
    public ResponseEntity<?> updateOverdueTasks(
            Authentication authentication) {

        User currentUser = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        int updatedCount =
                workflowAutomationService.updateOverdueTasks(
                        currentUser.getId()
                );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Workflow automation executed successfully",
                        "updatedTasks", updatedCount
                )
        );
    }

    // GET CURRENT USER'S OVERDUE TASK COUNT
    @GetMapping("/overdue-count")
    public ResponseEntity<?> getOverdueTaskCount(
            Authentication authentication) {

        User currentUser = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        long count =
                workflowAutomationService.getOverdueTaskCount(
                        currentUser.getId()
                );

        return ResponseEntity.ok(
                Map.of("overdueTaskCount", count)
        );
    }
}
