package com.workflowx.controller;

import com.workflowx.dto.CreateWorkflowRequest;
import com.workflowx.entity.Workflow;
import com.workflowx.security.JwtUserPrincipal;
import com.workflowx.service.WorkflowService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createWorkflow(
            @Valid @RequestBody CreateWorkflowRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal) {

        Workflow workflow = workflowService.createWorkflow(
            request.name(),
            request.description(),
            principal.tenantId()
        );

        return Map.of(
            "message", "Workflow created successfully",
            "workflowId", workflow.getId(),
            "name", workflow.getName(),
            "description", workflow.getDescription(),
            "status", workflow.getStatus(),
            "tenantId", principal.tenantId()
        );
    }

    @GetMapping
    public List<Workflow> getWorkflows(
            @AuthenticationPrincipal JwtUserPrincipal principal) {

        return workflowService.getWorkflows(principal.tenantId());
    }

    @GetMapping("/{id}")
    public Workflow getWorkflow(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal) {

        return workflowService.getWorkflow(id, principal.tenantId());
    }
}