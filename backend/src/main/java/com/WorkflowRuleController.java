
package com.smartworkflow;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/workflow-rules")
@CrossOrigin(origins = "http://localhost:3000")
public class WorkflowRuleController {

    private final WorkflowRuleRepository workflowRuleRepository;
    private final UserRepository userRepository;

    public WorkflowRuleController(
            WorkflowRuleRepository workflowRuleRepository,
            UserRepository userRepository) {
        this.workflowRuleRepository = workflowRuleRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    @GetMapping
    public ResponseEntity<List<WorkflowRule>> getRules(
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        return ResponseEntity.ok(
                workflowRuleRepository.findByUserId(user.getId()));
    }

    @PostMapping
    public ResponseEntity<WorkflowRule> createRule(
            @RequestBody WorkflowRule rule,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        rule.setId(null);
        rule.setUser(user);

        return ResponseEntity.ok(
                workflowRuleRepository.save(rule));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRule(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        WorkflowRule rule = workflowRuleRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Workflow rule not found"));

        if (!rule.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403)
                    .body("You cannot delete this rule.");
        }

        workflowRuleRepository.delete(rule);

        return ResponseEntity.ok("Workflow rule deleted successfully");
    }@PutMapping("/{id}/toggle")
public ResponseEntity<?> toggleRule(
        @PathVariable Long id,
        Authentication authentication) {

    User user = getCurrentUser(authentication);

    WorkflowRule rule = workflowRuleRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException("Workflow rule not found"));

    if (!rule.getUser().getId().equals(user.getId())) {
        return ResponseEntity.status(403)
                .body("You cannot update this rule.");
    }

    rule.setActive(!rule.isActive());

    return ResponseEntity.ok(
            workflowRuleRepository.save(rule));
}
}
