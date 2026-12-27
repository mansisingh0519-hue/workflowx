
package com.workflowx.security;

public record JwtUserPrincipal(
        Long userId,
        String email,
        Long tenantId,
        String role
) {
}
