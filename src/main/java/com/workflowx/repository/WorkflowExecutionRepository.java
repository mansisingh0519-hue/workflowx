package com.workflowx.repository;

import com.workflowx.entity.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WorkflowExecutionRepository
        extends JpaRepository<WorkflowExecution, Long> {

    List<WorkflowExecution> findAllByTenant_Id(Long tenantId);

    Optional<WorkflowExecution> findByIdAndTenant_Id(
        Long id, Long tenantId
    );
}