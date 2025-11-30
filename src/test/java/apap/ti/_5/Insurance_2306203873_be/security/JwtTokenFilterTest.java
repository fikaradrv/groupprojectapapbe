package apap.ti._5.Insurance_2306203873_be.security;

import apap.ti._5.Insurance_2306203873_be.restdto.response.auth.ValidateTokenResponseDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtTokenFilterTest {

    @Mock
    private JwtValidationService jwtValidationService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtTokenFilter jwtTokenFilter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_withValidToken_setsAuthentication() throws Exception {
        String token = "valid-token";
        ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
        tokenData.setId(UUID.randomUUID());
        tokenData.setUsername("testuser");
        tokenData.setEmail("test@example.com");
        tokenData.setName("Test User");
        tokenData.setRoleName("CUSTOMER");

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtValidationService.validateToken(token)).thenReturn(tokenData);

        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("testuser", SecurityContextHolder.getContext().getAuthentication().getName());
        verify(request, times(1)).setAttribute(eq("userId"), any());
        verify(request, times(1)).setAttribute(eq("username"), eq("testuser"));
        verify(request, times(1)).setAttribute(eq("email"), eq("test@example.com"));
        verify(request, times(1)).setAttribute(eq("name"), eq("Test User"));
        verify(request, times(1)).setAttribute(eq("role"), eq("CUSTOMER"));
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withInvalidToken_continuesFilterChain() throws Exception {
        String token = "invalid-token";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtValidationService.validateToken(token)).thenReturn(null);

        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withoutAuthorizationHeader_continuesFilterChain() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtValidationService, never()).validateToken(any());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withNonBearerToken_continuesFilterChain() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Basic token");

        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtValidationService, never()).validateToken(any());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withException_continuesFilterChain() throws Exception {
        String token = "token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtValidationService.validateToken(token)).thenThrow(new RuntimeException("Validation error"));

        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withBearerToken_extractsTokenCorrectly() throws Exception {
        String token = "valid-token";
        ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
        tokenData.setUsername("testuser");
        tokenData.setRoleName("CUSTOMER");

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtValidationService.validateToken(token)).thenReturn(tokenData);

        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        verify(jwtValidationService, times(1)).validateToken(token);
    }

    @Test
    void doFilterInternal_withBearerTokenAndWhitespace_extractsTokenCorrectly() throws Exception {
        // When header is "Bearer  valid-token" (with 2 spaces), substring(7) extracts " valid-token" (with leading space)
        String extractedToken = " valid-token";
        ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
        tokenData.setUsername("testuser");
        tokenData.setRoleName("CUSTOMER");

        when(request.getHeader("Authorization")).thenReturn("Bearer  valid-token");
        when(jwtValidationService.validateToken(extractedToken)).thenReturn(tokenData);

        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        verify(jwtValidationService, times(1)).validateToken(extractedToken);
    }
}

