package com.workflowx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWorkflowRequest(

    @NotBlank(message = "Workflow name is required")
    @Size(max = 150)
    String name,

    @Size(max = 1000)
    String description

) {}