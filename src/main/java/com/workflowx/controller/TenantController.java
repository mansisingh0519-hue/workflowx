package com.workflowx.controller;

import com.workflowx.dto.CreateTenantRequest;
import com.workflowx.entity.Tenant;
import com.workflowx.service.TenantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    // Register a new organisation
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tenant createTenant(
            @Valid @RequestBody CreateTenantRequest request) {

        return tenantService.createTenant(
            request.name(),
            request.slug()
        );
    }

    // Get all registered organisations
    @GetMapping
    public List<Tenant> getAllTenants() {
        return tenantService.getAllTenants();
    }
}