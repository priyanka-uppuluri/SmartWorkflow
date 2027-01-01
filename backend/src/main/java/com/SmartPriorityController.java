
package com.smartworkflow;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/smart-priority")
public class SmartPriorityController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final SmartPriorityService smartPriorityService;

    public SmartPriorityController(
            TaskRepository taskRepository,
            UserRepository userRepository,
            SmartPriorityService smartPriorityService) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.smartPriorityService = smartPriorityService;
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<?> getSmartPriority(
            @PathVariable Long taskId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Task task = taskRepository.findById(taskId).orElse(null);

        if (task == null ||
                !task.getProject().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        String suggestedPriority =
                smartPriorityService.calculatePriority(task);

        return ResponseEntity.ok(
                new SmartPriorityResponse(
                        task.getId(),
                        task.getTitle(),
                        task.getPriority(),
                        suggestedPriority
                )
        );
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getProjectSmartPriorities(
            @PathVariable Long projectId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Task> tasks = taskRepository.findByProjectId(projectId);

        if (tasks.stream().anyMatch(task ->
                !task.getProject().getUser().getId().equals(user.getId()))) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        List<SmartPriorityResponse> results = tasks.stream()
                .map(task -> new SmartPriorityResponse(
                        task.getId(),
                        task.getTitle(),
                        task.getPriority(),
                        smartPriorityService.calculatePriority(task)
                ))
                .toList();

        return ResponseEntity.ok(results);
    }
}
