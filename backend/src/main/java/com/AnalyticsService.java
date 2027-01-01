package com.smartworkflow;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public AnalyticsService(
            ProjectRepository projectRepository,
            TaskRepository taskRepository) {

        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    public AnalyticsResponse getUserAnalytics(Long userId) {

        List<Project> projects =
                projectRepository.findByUserId(userId);

        List<Task> tasks = projects.stream()
                .flatMap(project ->
                        taskRepository.findByProjectId(project.getId()).stream())
                .toList();

        long totalProjects = projects.size();
        long totalTasks = tasks.size();

        long completedTasks = tasks.stream()
                .filter(task ->
                        "DONE".equalsIgnoreCase(task.getStatus()))
                .count();

        long overdueTasks = tasks.stream()
                .filter(task ->
                        "OVERDUE".equalsIgnoreCase(task.getStatus()))
                .count();

        long pendingTasks = tasks.stream()
                .filter(task ->
                        !"DONE".equalsIgnoreCase(task.getStatus()))
                .count();

        long highPriorityTasks = tasks.stream()
                .filter(task ->
                        "HIGH".equalsIgnoreCase(task.getPriority()))
                .count();

        long mediumPriorityTasks = tasks.stream()
                .filter(task ->
                        "MEDIUM".equalsIgnoreCase(task.getPriority()))
                .count();

        long lowPriorityTasks = tasks.stream()
                .filter(task ->
                        "LOW".equalsIgnoreCase(task.getPriority()))
                .count();

        return new AnalyticsResponse(
                totalProjects,
                totalTasks,
                completedTasks,
                pendingTasks,
                overdueTasks,
                highPriorityTasks,
                mediumPriorityTasks,
                lowPriorityTasks
        );
    }
}