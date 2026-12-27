

package com.workflowx.service;
import com.workflowx.enums.Role;
import com.workflowx.entity.Tenant;
import com.workflowx.entity.User;
import com.workflowx.repository.TenantRepository;
import com.workflowx.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(
            String name,
            String email,
            String password,
            Long tenantId) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Organisation not found"
                    )
                );

        String normalizedEmail = email.trim().toLowerCase();

        if (userRepository.existsByEmailAndTenant_Id(normalizedEmail, tenantId)) {
                

            throw new IllegalArgumentException(
                "This email is already registered in this organisation"
            );
        }

        User user = new User();

        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(password));
       user.setRole(Role.EMPLOYEE);
        user.setTenant(tenant);

        return userRepository.save(user);
    }
}
