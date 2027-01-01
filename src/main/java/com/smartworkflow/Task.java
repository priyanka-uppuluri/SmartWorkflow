
package com.smartworkflow;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String status = "TODO";

    @Column(nullable = false)
    private String priority = "MEDIUM";

    private LocalDate dueDate;

    private LocalDateTime createdAt = LocalDateTime.now();

    // Project to which this task belongs
    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    // User assigned to this task
    @ManyToOne
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

    // Task that must be completed first
    @ManyToOne
    @JoinColumn(name = "depends_on_task_id")
    private Task dependsOnTask;

    // Tasks that depend on this task
    @JsonIgnore
    @OneToMany(mappedBy = "dependsOnTask")
    private List<Task> dependentTasks = new ArrayList<>();

    public Task() {
    }

    // ID
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // TITLE
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // DESCRIPTION
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // STATUS
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // PRIORITY
    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    // DUE DATE
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    // CREATED DATE
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // PROJECT
    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    // ASSIGNED USER
    public User getAssignedUser() {
        return assignedUser;
    }

    public void setAssignedUser(User assignedUser) {
        this.assignedUser = assignedUser;
    }

    // DEPENDENCY TASK
    public Task getDependsOnTask() {
        return dependsOnTask;
    }

    public void setDependsOnTask(Task dependsOnTask) {
        this.dependsOnTask = dependsOnTask;
    }

    // DEPENDENT TASKS
    public List<Task> getDependentTasks() {
        return dependentTasks;
    }

    public void setDependentTasks(List<Task> dependentTasks) {
        this.dependentTasks = dependentTasks;
    }
}
