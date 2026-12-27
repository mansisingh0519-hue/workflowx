package com.workflowx.repository;

import com.workflowx.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findAllByTenant_Id(Long tenantId);

    Optional<Incident> findByIdAndTenant_Id(Long id, Long tenantId);
}