package com.iiitb.erp.security;

import com.iiitb.erp.service.RoleService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

/**
 * Turns a verified Google ID token into a Spring Security login.
 * The role (ROLE_ADMIN / ROLE_USER) comes from our database, not from Google.
 * Created in SecurityConfig (not a @Component, so Spring MVC doesn't register it as a converter).
 */
public class GoogleJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final RoleService roleService;

    public GoogleJwtAuthenticationConverter(RoleService roleService) {
        this.roleService = roleService;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        boolean verified = Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"));
        Role role = verified ? roleService.resolveRole(email) : Role.NONE;
        List<GrantedAuthority> authorities = role == Role.NONE
                ? List.of()
                : List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
        return new JwtAuthenticationToken(jwt, authorities, email);
    }
}
