
package com.workflowx.controller;

import com.workflowx.dto.StartExecutionRequest;
import com.workflowx.entity.WorkflowExecution;
import com.workflowx.security.JwtUserPrincipal;
import com.workflowx.service.WorkflowExecutionService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/executions")
public class WorkflowExecutionController {

    private final WorkflowExecutionService executionService;

    public WorkflowExecutionController(
        WorkflowExecutionService executionService
    ) {
        this.executionService = executionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> startExecution(
        @Valid @RequestBody StartExecutionRequest request,
        @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        WorkflowExecution execution = executionService.startExecution(
            request.workflowId(),
            principal.tenantId()
        );

        return Map.of(
            "message", "Workflow execution started",
            "executionId", execution.getId(),
            "workflowId", execution.getWorkflow().getId(),
            "status", execution.getStatus(),
            "startedAt", execution.getStartedAt()
        );
    }

    @GetMapping
    public List<Map<String, Object>> getExecutions(
        @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return executionService.getExecutions(principal.tenantId())
            .stream()
            .map(execution -> Map.<String, Object>of(
                "executionId", execution.getId(),
                "workflowId", execution.getWorkflow().getId(),
                "workflowName", execution.getWorkflow().getName(),
                "status", execution.getStatus(),
                "startedAt", execution.getStartedAt()
            ))
            .toList();
    }

    @PatchMapping("/{id}/status")
    public Map<String, Object> updateStatus(
        @PathVariable Long id,
        @RequestParam String status,
        @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        WorkflowExecution execution = executionService.updateStatus(
            id,
            principal.tenantId(),
            status.toUpperCase()
        );

        return Map.of(
            "message", "Execution status updated",
            "executionId", execution.getId(),
            "status", execution.getStatus()
        );
    }
}

