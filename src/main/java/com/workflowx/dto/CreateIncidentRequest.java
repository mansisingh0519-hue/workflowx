package com.workflowx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(

    @NotBlank(message = "Incident title is required")
    @Size(max = 150)
    String title,

    @Size(max = 1000)
    String description,

    @Pattern(
        regexp = "LOW|MEDIUM|HIGH|CRITICAL",
        message = "Priority must be LOW, MEDIUM, HIGH or CRITICAL"
    )
    String priority

) {}