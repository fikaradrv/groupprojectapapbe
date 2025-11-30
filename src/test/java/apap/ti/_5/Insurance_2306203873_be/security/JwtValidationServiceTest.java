package apap.ti._5.Insurance_2306203873_be.security;

import apap.ti._5.Insurance_2306203873_be.restdto.response.auth.ValidateTokenResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtValidationServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private JwtValidationService jwtValidationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtValidationService, "ssoAuthBaseUrl", "http://localhost:8083");
        ReflectionTestUtils.setField(jwtValidationService, "webClient", webClient);
    }

    @Test
    void validateToken_withValidToken_returnsValidateTokenResponseDTO() {
        String token = "valid-token";
        UUID userId = UUID.randomUUID();

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("token", token);
        dataMap.put("id", userId.toString());
        dataMap.put("username", "testuser");
        dataMap.put("email", "test@example.com");
        dataMap.put("name", "Test User");
        dataMap.put("roleName", "CUSTOMER");

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", HttpStatus.OK.value());
        responseMap.put("data", dataMap);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(responseMap));

        ValidateTokenResponseDTO result = jwtValidationService.validateToken(token);

        assertNotNull(result);
        assertEquals(token, result.getToken());
        assertEquals(userId, result.getId());
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("Test User", result.getName());
        assertEquals("CUSTOMER", result.getRoleName());
    }

    @Test
    void validateToken_withInvalidStatus_returnsNull() {
        String token = "invalid-token";

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", HttpStatus.UNAUTHORIZED.value());
        responseMap.put("data", null);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(responseMap));

        ValidateTokenResponseDTO result = jwtValidationService.validateToken(token);

        assertNull(result);
    }

    @Test
    void validateToken_withNullData_returnsNull() {
        String token = "token";

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", HttpStatus.OK.value());
        responseMap.put("data", null);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(responseMap));

        ValidateTokenResponseDTO result = jwtValidationService.validateToken(token);

        assertNull(result);
    }

    @Test
    void validateToken_withNullResponse_returnsNull() {
        String token = "token";

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.empty());

        ValidateTokenResponseDTO result = jwtValidationService.validateToken(token);

        assertNull(result);
    }

    @Test
    void validateToken_withUnauthorizedException_returnsNull() {
        String token = "token";

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        WebClientResponseException unauthorizedException = WebClientResponseException.create(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                null, null, null);
        when(responseSpec.bodyToMono(Map.class))
                .thenReturn(Mono.error(unauthorizedException));

        ValidateTokenResponseDTO result = jwtValidationService.validateToken(token);

        assertNull(result);
    }

    @Test
    void validateToken_withOtherException_throwsRuntimeException() {
        String token = "token";

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class))
                .thenReturn(Mono.error(new RuntimeException("Network error")));

        assertThrows(RuntimeException.class, () -> {
            jwtValidationService.validateToken(token);
        });
    }

    @Test
    void isTokenValid_withValidToken_returnsTrue() {
        String token = "valid-token";
        UUID userId = UUID.randomUUID();

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("token", token);
        dataMap.put("id", userId.toString());
        dataMap.put("username", "testuser");
        dataMap.put("roleName", "CUSTOMER");

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", HttpStatus.OK.value());
        responseMap.put("data", dataMap);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(responseMap));

        boolean result = jwtValidationService.isTokenValid(token);

        assertTrue(result);
    }

    @Test
    void isTokenValid_withInvalidToken_returnsFalse() {
        String token = "invalid-token";

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.empty());

        boolean result = jwtValidationService.isTokenValid(token);

        assertFalse(result);
    }

    @Test
    void isTokenValid_withException_returnsFalse() {
        String token = "token";

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/auth/validate-token")).thenReturn(requestBodySpec);
        when(requestBodySpec.header("Authorization", "Bearer " + token)).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class))
                .thenReturn(Mono.error(new RuntimeException("Error")));

        boolean result = jwtValidationService.isTokenValid(token);

        assertFalse(result);
    }
}

