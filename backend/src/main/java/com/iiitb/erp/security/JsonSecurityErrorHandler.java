package com.iiitb.erp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.erp.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

/** Sends 401 / 403 as the same JSON shape as every other API error. */
@Component
public class JsonSecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public JsonSecurityErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /** 401: no token, expired token or a token not issued for this app. */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        boolean hadToken = request.getHeader("Authorization") != null;
        String message = hadToken
                ? "Your sign-in has expired or is invalid. Please sign in with Google again."
                : "Please sign in with Google.";
        write(response, HttpStatus.UNAUTHORIZED, message);
    }

    /** 403: signed in, but the role does not allow this action. */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String message = auth != null && auth.getAuthorities().isEmpty()
                ? "The Google account " + auth.getName() + " is not registered in the ERP."
                : "You do not have permission to do this.";
        write(response, HttpStatus.FORBIDDEN, message);
    }

    private void write(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(),
                ErrorResponse.of(status.value(), status.getReasonPhrase(), message, Map.of()));
    }
}
