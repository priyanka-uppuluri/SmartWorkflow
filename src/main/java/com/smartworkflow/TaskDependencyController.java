
package com.smartworkflow;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/task-dependencies")
public class TaskDependencyController {

    private final TaskDependencyRepository dependencyRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskDependencyController(
            TaskDependencyRepository dependencyRepository,
            TaskRepository taskRepository,
            UserRepository userRepository) {

        this.dependencyRepository = dependencyRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // Add a dependency
    @PostMapping("/{taskId}")
    public ResponseEntity<?> addDependency(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskDependencyRequest request,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Task task = taskRepository.findById(taskId).orElse(null);
        Task dependsOnTask = taskRepository
                .findById(request.getDependsOnTaskId()).orElse(null);

        if (task == null || dependsOnTask == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        if (!ownsTask(task, user) || !ownsTask(dependsOnTask, user)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        if (!task.getProject().getId()
                .equals(dependsOnTask.getProject().getId())) {
            return ResponseEntity.badRequest()
                    .body("Tasks must belong to the same project");
        }

        if (taskId.equals(request.getDependsOnTaskId())) {
            return ResponseEntity.badRequest()
                    .body("A task cannot depend on itself");
        }

        if (dependencyRepository.existsByTaskIdAndDependsOnTaskId(
                taskId, request.getDependsOnTaskId())) {
            return ResponseEntity.badRequest()
                    .body("Dependency already exists");
        }

        if (wouldCreateCycle(taskId, request.getDependsOnTaskId())) {
            return ResponseEntity.badRequest()
                    .body("Circular dependency is not allowed");
        }

        TaskDependency dependency = new TaskDependency();
        dependency.setTask(task);
        dependency.setDependsOnTask(dependsOnTask);

        dependencyRepository.save(dependency);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Task dependency added successfully");
    }

    // Get dependencies of a task
    @GetMapping("/{taskId}")
    public ResponseEntity<?> getDependencies(
            @PathVariable Long taskId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Task task = taskRepository.findById(taskId).orElse(null);

        if (task == null || !ownsTask(task, user)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        List<Long> dependencyTaskIds = dependencyRepository
                .findByTaskId(taskId)
                .stream()
                .map(dependency ->
                        dependency.getDependsOnTask().getId())
                .toList();

        return ResponseEntity.ok(dependencyTaskIds);
    }

    // Delete a dependency
    @DeleteMapping("/{taskId}/{dependsOnTaskId}")
    public ResponseEntity<?> deleteDependency(
            @PathVariable Long taskId,
            @PathVariable Long dependsOnTaskId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Task task = taskRepository.findById(taskId).orElse(null);
        Task dependsOnTask = taskRepository.findById(dependsOnTaskId)
                .orElse(null);

        if (task == null || dependsOnTask == null ||
                !ownsTask(task, user) || !ownsTask(dependsOnTask, user)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        TaskDependency dependency = dependencyRepository
                .findByTaskId(taskId)
                .stream()
                .filter(d -> d.getDependsOnTask().getId()
                        .equals(dependsOnTaskId))
                .findFirst()
                .orElse(null);

        if (dependency == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Dependency not found");
        }

        dependencyRepository.delete(dependency);

        return ResponseEntity.ok("Dependency deleted successfully");
    }

    // Check whether a task belongs to the logged-in user's project
    private boolean ownsTask(Task task, User user) {
        return task.getProject().getUser().getId().equals(user.getId());
    }

    // Prevent circular dependencies
    private boolean wouldCreateCycle(
            Long taskId, Long dependsOnTaskId) {

        Set<Long> visited = new HashSet<>();
        Deque<Long> stack = new ArrayDeque<>();

        stack.push(dependsOnTaskId);

        while (!stack.isEmpty()) {
            Long currentId = stack.pop();

            if (currentId.equals(taskId)) {
                return true;
            }

            if (!visited.add(currentId)) {
                continue;
            }

            List<TaskDependency> dependencies =
                    dependencyRepository.findByTaskId(currentId);

            for (TaskDependency dependency : dependencies) {
                stack.push(dependency.getDependsOnTask().getId());
            }
        }

        return false;
    }
}
