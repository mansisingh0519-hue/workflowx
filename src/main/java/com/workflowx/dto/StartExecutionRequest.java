package com.workflowx.dto;

import jakarta.validation.constraints.NotNull;

public record StartExecutionRequest(
    @NotNull(message = "Workflow ID is required")
    Long workflowId
) {}