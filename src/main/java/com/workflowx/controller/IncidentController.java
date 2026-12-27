package com.workflowx.controller;

import com.workflowx.dto.CreateIncidentRequest;
import com.workflowx.entity.Incident;
import com.workflowx.security.JwtUserPrincipal;
import com.workflowx.service.IncidentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employee/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident createIncident(
            @Valid @RequestBody CreateIncidentRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal) {

        return incidentService.createIncident(
            request.title(),
            request.description(),
            request.priority(),
            principal.tenantId()
        );
    }

    @GetMapping
    public List<Incident> getIncidents(
            @AuthenticationPrincipal JwtUserPrincipal principal) {

        return incidentService.getIncidents(principal.tenantId());
    }

    @PatchMapping("/{id}/status")
    public Map<String, Object> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @AuthenticationPrincipal JwtUserPrincipal principal) {

        Incident incident = incidentService.updateStatus(
            id, principal.tenantId(), status.toUpperCase()
        );

        return Map.of(
            "message", "Incident status updated",
            "incidentId", incident.getId(),
            "status", incident.getStatus()
        );
    }
}