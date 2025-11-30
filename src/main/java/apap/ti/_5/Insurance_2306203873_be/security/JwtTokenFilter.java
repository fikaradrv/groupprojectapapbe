package apap.ti._5.Insurance_2306203873_be.security;

import apap.ti._5.Insurance_2306203873_be.restdto.response.auth.ValidateTokenResponseDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenFilter.class);

    @Autowired
    private JwtValidationService jwtValidationService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        
        // Skip JWT validation for public endpoints
        if (path.startsWith("/api/auth/") || 
            path.startsWith("/swagger-ui") || 
            path.startsWith("/v3/api-docs") || 
            path.startsWith("/api/docs/") ||
            path.equals("/api/insuranceplans/count") ||
            path.equals("/api/policies/count") ||
            path.equals("/api/claims/count") ||
            path.equals("/api/insurance/payment/callback")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            String jwt = parseJwt(request);
            
            if (jwt != null) {
                // Validate token via SSO service (ti-2306245680)
                ValidateTokenResponseDTO tokenData = jwtValidationService.validateToken(jwt);
                
                if (tokenData != null) {
                    // Create authentication object
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + tokenData.getRoleName());
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            tokenData.getUsername(),
                            null,
                            Collections.singletonList(authority)
                    );
                    
                    // Set user details in request attribute for later use
                    request.setAttribute("userId", tokenData.getId());
                    request.setAttribute("username", tokenData.getUsername());
                    request.setAttribute("email", tokenData.getEmail());
                    request.setAttribute("name", tokenData.getName());
                    request.setAttribute("role", tokenData.getRoleName());
                    
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    logger.warn("JWT token validation failed via SSO service");
                }
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e.getMessage());
        }
        
        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        
        return null;
    }
}

