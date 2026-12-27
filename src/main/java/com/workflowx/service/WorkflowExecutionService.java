package com.workflowx.service;

import com.workflowx.entity.Tenant;
import com.workflowx.entity.Workflow;
import com.workflowx.entity.WorkflowExecution;
import com.workflowx.repository.TenantRepository;
import com.workflowx.repository.WorkflowRepository;
import com.workflowx.repository.WorkflowExecutionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkflowExecutionService {

    private final WorkflowExecutionRepository executionRepository;
    private final WorkflowRepository workflowRepository;
    private final TenantRepository tenantRepository;

    public WorkflowExecutionService(
        WorkflowExecutionRepository executionRepository,
        WorkflowRepository workflowRepository,
        TenantRepository tenantRepository
    ) {
        this.executionRepository = executionRepository;
        this.workflowRepository = workflowRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public WorkflowExecution startExecution(Long workflowId, Long tenantId) {

        Workflow workflow = workflowRepository
            .findByIdAndTenant_Id(workflowId, tenantId)
            .orElseThrow(() ->
                new IllegalArgumentException("Workflow not found"));

        Tenant tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() ->
                new IllegalArgumentException("Organisation not found"));

        WorkflowExecution execution = new WorkflowExecution();
        execution.setWorkflow(workflow);
        execution.setTenant(tenant);
        execution.setStatus("RUNNING");

        return executionRepository.save(execution);
    }

    public List<WorkflowExecution> getExecutions(Long tenantId) {
        return executionRepository.findAllByTenant_Id(tenantId);
    }

    @Transactional
    public WorkflowExecution updateStatus(
        Long executionId, Long tenantId, String status
    ) {
        if (!List.of("RUNNING", "COMPLETED", "FAILED").contains(status)) {
            throw new IllegalArgumentException("Invalid execution status");
        }

        WorkflowExecution execution = executionRepository
            .findByIdAndTenant_Id(executionId, tenantId)
            .orElseThrow(() ->
                new IllegalArgumentException("Execution not found"));

        execution.setStatus(status);

        if (status.equals("COMPLETED") || status.equals("FAILED")) {
            execution.setCompletedAt(LocalDateTime.now());
        } else {
            execution.setCompletedAt(null);
        }

        return executionRepository.save(execution);
    }
}