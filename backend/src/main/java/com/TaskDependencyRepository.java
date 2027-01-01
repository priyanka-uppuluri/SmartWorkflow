
package com.smartworkflow;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskDependencyRepository
        extends JpaRepository<TaskDependency, Long> {

    List<TaskDependency> findByTaskId(Long taskId);

    List<TaskDependency> findByDependsOnTaskId(Long taskId);

    boolean existsByTaskIdAndDependsOnTaskId(
            Long taskId,
            Long dependsOnTaskId
    );

    void deleteByTaskIdAndDependsOnTaskId(
            Long taskId,
            Long dependsOnTaskId
    );
}
