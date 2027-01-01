
package com.smartworkflow;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final SmartPriorityService smartPriorityService;
    public TaskController(
        TaskRepository taskRepository,
        ProjectRepository projectRepository,
        UserRepository userRepository,
        SmartPriorityService smartPriorityService) {

    this.taskRepository = taskRepository;
    this.projectRepository = projectRepository;
    this.userRepository = userRepository;
    this.smartPriorityService = smartPriorityService;
}

    // CREATE TASK
    @PostMapping("/project/{projectId}")
    public ResponseEntity<?> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody TaskRequest request,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        Project project = projectRepository
                .findById(projectId).orElse(null);

        if (project == null ||
                !project.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());

        task.setPriority(
                request.getPriority() == null ||
                request.getPriority().isBlank()
                        ? "MEDIUM" : request.getPriority()
        );

        task.setDueDate(request.getDueDate());
        task.setProject(project);

        if (request.getAssignedUserId() != null) {
            User assignedUser = userRepository
                    .findById(request.getAssignedUserId())
                    .orElse(null);

            if (assignedUser == null) {
                return ResponseEntity.badRequest()
                        .body("Assigned user not found");
            }

            task.setAssignedUser(assignedUser);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskRepository.save(task));
    }

    // GET ALL TASKS IN A PROJECT
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getProjectTasks(
            @PathVariable Long projectId,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        Project project = projectRepository
                .findById(projectId).orElse(null);

        if (project == null ||
                !project.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        return ResponseEntity.ok(
                taskRepository.findByProjectId(projectId)
        );
    }

    // GET TASK BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getTaskById(
            @PathVariable Long id,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);
        Task task = getOwnedTask(id, currentUser);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        return ResponseEntity.ok(task);
    }

    // UPDATE TASK
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);
        Task task = getOwnedTask(id, currentUser);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());

        if (request.getPriority() != null &&
                !request.getPriority().isBlank()) {
            task.setPriority(request.getPriority());
        }

        task.setDueDate(request.getDueDate());

        if (request.getAssignedUserId() != null) {
            User assignedUser = userRepository
                    .findById(request.getAssignedUserId())
                    .orElse(null);

            if (assignedUser == null) {
                return ResponseEntity.badRequest()
                        .body("Assigned user not found");
            }

            task.setAssignedUser(assignedUser);
        } else {
            task.setAssignedUser(null);
        }

        return ResponseEntity.ok(taskRepository.save(task));
    }

    // UPDATE TASK STATUS
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateTaskStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);
        Task task = getOwnedTask(id, currentUser);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        Set<String> allowedStatuses = Set.of(
                "TODO", "IN_PROGRESS", "DONE", "OVERDUE"
        );

        if (request.getStatus() == null ||
                !allowedStatuses.contains(request.getStatus())) {
            return ResponseEntity.badRequest()
                    .body("Invalid task status");
        }

        if (task.getDependsOnTask() != null &&
                (request.getStatus().equals("IN_PROGRESS") ||
                 request.getStatus().equals("DONE")) &&
                !task.getDependsOnTask().getStatus().equals("DONE")) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Complete the prerequisite task first.");
        }

        task.setStatus(request.getStatus());

        return ResponseEntity.ok(taskRepository.save(task));
    }

    // SET TASK DEPENDENCY
    @PutMapping("/{id}/dependency")
    public ResponseEntity<?> setTaskDependency(
            @PathVariable Long id,
            @Valid @RequestBody TaskDependencyRequest request,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);
        Task task = getOwnedTask(id, currentUser);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        Task dependencyTask = taskRepository
                .findById(request.getDependsOnTaskId())
                .orElse(null);

        if (dependencyTask == null ||
                !dependencyTask.getProject().getUser()
                        .getId().equals(currentUser.getId())) {
            return ResponseEntity.badRequest()
                    .body("Dependency task not found");
        }

        if (task.getId().equals(dependencyTask.getId())) {
            return ResponseEntity.badRequest()
                    .body("A task cannot depend on itself");
        }

        if (!task.getProject().getId()
                .equals(dependencyTask.getProject().getId())) {
            return ResponseEntity.badRequest()
                    .body("Tasks must belong to the same project");
        }

        if (createsCircularDependency(task, dependencyTask)) {
            return ResponseEntity.badRequest()
                    .body("Circular dependency is not allowed");
        }

        task.setDependsOnTask(dependencyTask);
        taskRepository.save(task);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Task dependency added successfully",
                        "taskId", task.getId(),
                        "dependsOnTaskId", dependencyTask.getId(),
                        "dependsOnTaskTitle", dependencyTask.getTitle()
                )
        );
    }

    // VIEW TASK DEPENDENCY
    @GetMapping("/{id}/dependency")
    public ResponseEntity<?> getTaskDependency(
            @PathVariable Long id,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);
        Task task = getOwnedTask(id, currentUser);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        Task dependency = task.getDependsOnTask();

        if (dependency == null) {
            return ResponseEntity.ok(
                    Map.of("message", "This task has no dependency")
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "taskId", task.getId(),
                        "dependsOnTaskId", dependency.getId(),
                        "dependsOnTaskTitle", dependency.getTitle(),
                        "dependsOnTaskStatus", dependency.getStatus()
                )
        );
    }

    // REMOVE TASK DEPENDENCY
    @DeleteMapping("/{id}/dependency")
    public ResponseEntity<?> removeTaskDependency(
            @PathVariable Long id,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);
        Task task = getOwnedTask(id, currentUser);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        task.setDependsOnTask(null);
        taskRepository.save(task);

        return ResponseEntity.ok(
                "Task dependency removed successfully"
        );
    }

    // DELETE TASK
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(
            @PathVariable Long id,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);
        Task task = getOwnedTask(id, currentUser);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        List<Task> dependentTasks =
                taskRepository.findByDependsOnTaskId(id);

        if (!dependentTasks.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Remove the dependencies from other tasks before deleting this task.");
        }

        taskRepository.delete(task);

        return ResponseEntity.ok("Task deleted successfully");
    }

    // GET CURRENT USER
    private User getCurrentUser(Authentication authentication) {
        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // GET TASK OWNED BY CURRENT USER
    private Task getOwnedTask(Long id, User currentUser) {

        Task task = taskRepository.findById(id).orElse(null);

        if (task == null ||
                !task.getProject().getUser()
                        .getId().equals(currentUser.getId())) {
            return null;
        }

        return task;
    }

    // CHECK CIRCULAR DEPENDENCY
    private boolean createsCircularDependency(
            Task task,
            Task dependencyTask) {

        Set<Long> visited = new HashSet<>();
        Task current = dependencyTask;

        while (current != null) {

            if (current.getId().equals(task.getId())) {
                return true;
            }

            if (!visited.add(current.getId())) {
                return true;
            }

            current = current.getDependsOnTask();
        }

        return false;
    }
    // CALCULATE SMART TASK PRIORITY
@GetMapping("/{id}/smart-priority")
public ResponseEntity<?> calculateSmartPriority(
        @PathVariable Long id,
        Authentication authentication) {

    User currentUser = getCurrentUser(authentication);

    Task task = getOwnedTask(id, currentUser);

    if (task == null) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Task not found");
    }

    String recommendedPriority =
            smartPriorityService.calculatePriority(task);

    return ResponseEntity.ok(
            Map.of(
                    "taskId", task.getId(),
                    "taskTitle", task.getTitle(),
                    "currentPriority", task.getPriority(),
                    "recommendedPriority", recommendedPriority,
                    "dueDate", task.getDueDate() == null
                            ? "No due date"
                            : task.getDueDate().toString()
            )
    );
}
}
