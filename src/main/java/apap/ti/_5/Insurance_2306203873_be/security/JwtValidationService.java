package apap.ti._5.Insurance_2306203873_be.security;

import apap.ti._5.Insurance_2306203873_be.restdto.response.auth.ValidateTokenResponseDTO;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.Map;

@Service
public class JwtValidationService {

    @Value("${sso.auth.base-url:http://localhost:8083}")
    private String ssoAuthBaseUrl;

    private WebClient webClient;

    @PostConstruct
    public void initWebClient() {
        this.webClient = WebClient.builder()
                .baseUrl(ssoAuthBaseUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    /**
     * Validate JWT token by calling SSO auth service (ti-2306245680)
     * @param token JWT token to validate
     * @return ValidateTokenResponseDTO if valid, null if invalid
     */
    public ValidateTokenResponseDTO validateToken(String token) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> responseMap = webClient.post()
                    .uri("/api/auth/validate-token")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            if (responseMap != null) {
                Integer status = (Integer) responseMap.get("status");
                if (status != null && status == HttpStatus.OK.value()) {
                    Object dataObj = responseMap.get("data");
                    if (dataObj != null) {
                        // Convert Map to ValidateTokenResponseDTO
                        @SuppressWarnings("unchecked")
                        Map<String, Object> dataMap = (Map<String, Object>) dataObj;
                        
                        ValidateTokenResponseDTO dto = new ValidateTokenResponseDTO();
                        dto.setToken((String) dataMap.get("token"));
                        if (dataMap.get("id") != null) {
                            String idStr = dataMap.get("id").toString();
                            dto.setId(java.util.UUID.fromString(idStr));
                        }
                        dto.setUsername((String) dataMap.get("username"));
                        dto.setEmail((String) dataMap.get("email"));
                        dto.setName((String) dataMap.get("name"));
                        dto.setRoleName((String) dataMap.get("roleName"));
                        
                        return dto;
                    }
                }
            }
            
            return null;
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                return null;
            }
            throw new RuntimeException("Error validating token: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error validating token: " + e.getMessage(), e);
        }
    }

    /**
     * Check if token is valid
     * @param token JWT token to check
     * @return true if valid, false otherwise
     */
    public boolean isTokenValid(String token) {
        try {
            ValidateTokenResponseDTO result = validateToken(token);
            return result != null;
        } catch (Exception e) {
            return false;
        }
    }
}

