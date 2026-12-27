package com.workflowx.repository;

import com.workflowx.entity.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    List<Workflow> findAllByTenant_Id(Long tenantId);

    Optional<Workflow> findByIdAndTenant_Id(Long id, Long tenantId);
}