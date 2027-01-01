
package com.smartworkflow;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkflowRuleRepository
        extends JpaRepository<WorkflowRule, Long> {

    List<WorkflowRule> findByUserId(Long userId);
}
