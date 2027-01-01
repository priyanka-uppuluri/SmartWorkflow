
package com.smartworkflow;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssignedUserId(Long userId);

    List<Task> findByStatus(String status);

    List<Task> findByPriority(String priority);

    // Find tasks that depend on a particular task
    List<Task> findByDependsOnTaskId(Long taskId);

    // Find tasks within a project
    List<Task> findByProjectIdAndIdNot(Long projectId, Long taskId);
    List<Task> findByProject_User_Id(Long userId);
}
