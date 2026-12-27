package com.workflowx.service;

import com.workflowx.entity.Workflow;
import com.workflowx.repository.WorkflowRepository;
import com.workflowx.repository.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final TenantRepository tenantRepository;

    public WorkflowService(
            WorkflowRepository workflowRepository,
            TenantRepository tenantRepository) {
        this.workflowRepository = workflowRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public Workflow createWorkflow(
            String name, String description, Long tenantId) {

        var tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Organisation not found")
                );

        Workflow workflow = new Workflow();
        workflow.setName(name.trim());
        workflow.setDescription(description);
        workflow.setTenant(tenant);

        return workflowRepository.save(workflow);
    }

    public List<Workflow> getWorkflows(Long tenantId) {
        return workflowRepository.findAllByTenant_Id(tenantId);
    }

    public Workflow getWorkflow(Long id, Long tenantId) {
        return workflowRepository.findByIdAndTenant_Id(id, tenantId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Workflow not found")
                );
    }
}