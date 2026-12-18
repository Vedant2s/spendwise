package com.spendwise.security.jwt;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @Test
    void doFilterInternal_shouldReturnUnauthorized_whenJwtSignatureIsInvalid()
            throws Exception {
        when(request.getHeader("Authorization"))
                .thenReturn("Bearer invalid-token");
        when(jwtService.extractUsername("invalid-token"))
                .thenThrow(new SignatureException("Invalid signature"));

        filter.doFilterInternal(request, response, filterChain);

        verify(response).sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Invalid or expired token");
        verify(filterChain, never()).doFilter(request, response);
    }
}
