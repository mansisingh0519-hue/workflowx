package com.workflowx.service;

import com.workflowx.entity.Tenant;
import com.workflowx.repository.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public Tenant createTenant(String name, String slug) {

        if (tenantRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException(
                "An organization with this slug already exists"
            );
        }

        Tenant tenant = new Tenant();
        tenant.setName(name);
        tenant.setSlug(slug.toLowerCase());

        return tenantRepository.save(tenant);
    }

    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }
}
