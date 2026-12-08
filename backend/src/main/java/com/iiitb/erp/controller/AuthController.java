package com.iiitb.erp.controller;

import com.iiitb.erp.dto.UserInfo;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** Called by React right after Google sign-in to learn the user's role. */
    @GetMapping("/me")
    public UserInfo me(JwtAuthenticationToken auth) {
        String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst()
                .orElse("NONE");
        return new UserInfo(auth.getName(),
                auth.getToken().getClaimAsString("name"),
                auth.getToken().getClaimAsString("picture"),
                role);
    }
}
