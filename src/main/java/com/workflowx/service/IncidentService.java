package com.workflowx.service;

import com.workflowx.entity.Incident;
import com.workflowx.repository.IncidentRepository;
import com.workflowx.repository.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final TenantRepository tenantRepository;

    public IncidentService(
            IncidentRepository incidentRepository,
            TenantRepository tenantRepository) {
        this.incidentRepository = incidentRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public Incident createIncident(
            String title, String description,
            String priority, Long tenantId) {

        var tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Organisation not found")
                );

        Incident incident = new Incident();
        incident.setTitle(title.trim());
        incident.setDescription(description);
        incident.setPriority(
            priority == null ? "MEDIUM" : priority
        );
        incident.setTenant(tenant);

        return incidentRepository.save(incident);
    }

    public List<Incident> getIncidents(Long tenantId) {
        return incidentRepository.findAllByTenant_Id(tenantId);
    }

    @Transactional
    public Incident updateStatus(
            Long incidentId, Long tenantId, String status) {

        if (!List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED")
                .contains(status)) {
            throw new IllegalArgumentException("Invalid incident status");
        }

        Incident incident = incidentRepository
                .findByIdAndTenant_Id(incidentId, tenantId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Incident not found")
                );

        incident.setStatus(status);
        return incidentRepository.save(incident);
    }
}