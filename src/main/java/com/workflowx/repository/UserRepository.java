package com.workflowx.repository;

import com.workflowx.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAndTenant_Id(String email, Long tenantId);

    boolean existsByEmailAndTenant_Id(String email, Long tenantId);
}