package com.workflowx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTenantRequest(

    @NotBlank(message = "Organisation name is required")
    @Size(max = 150, message = "Organisation name cannot exceed 150 characters")
    String name,

    @NotBlank(message = "Organisation slug is required")
    @Size(max = 100, message = "Slug cannot exceed 100 characters")
    @Pattern(
        regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$",
        message = "Slug must contain lowercase letters, numbers, and hyphens only"
    )
    String slug

) {
}