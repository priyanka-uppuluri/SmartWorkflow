package com.smartworkflow;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskHistoryController {

    private final TaskHistoryRepository repository;

    public TaskHistoryController(TaskHistoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/history")
    public List<TaskHistory> getTaskHistory() {
        return repository.findAll();
    }

    @GetMapping("/latest")
    public List<TaskHistory> getLatestTasks() {
        return repository.findTop5ByOrderByIdDesc();
    }
}