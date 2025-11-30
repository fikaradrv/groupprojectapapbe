package apap.ti._5.Insurance_2306203873_be.restclient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProfileServiceClientTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private ProfileServiceClient profileServiceClient;

    private UUID testUserId;
    private String bearerToken;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(profileServiceClient, "profileServiceBaseUrl", "http://localhost:8083/api/profile");
        ReflectionTestUtils.setField(profileServiceClient, "webClient", webClient);
        
        testUserId = UUID.randomUUID();
        bearerToken = "Bearer test-token";
    }

    @Test
    void fetchEndUserDetail_whenValid_returnsProfileDetailResponse() {
        ProfileServiceClient.ProfileDetailResponse profileDetail = new ProfileServiceClient.ProfileDetailResponse();
        profileDetail.setId(testUserId);
        profileDetail.setUsername("testuser");
        profileDetail.setEmail("test@example.com");
        profileDetail.setSaldo(100000L);

        ProfileServiceClient.BaseResponse<ProfileServiceClient.ProfileDetailResponse> baseResponse =
                new ProfileServiceClient.BaseResponse<>();
        baseResponse.setStatus(200);
        baseResponse.setData(profileDetail);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header(anyString(), anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(baseResponse));

        ProfileServiceClient.ProfileDetailResponse result = 
                profileServiceClient.fetchEndUserDetail(testUserId, bearerToken);

        assertNotNull(result);
        assertEquals(testUserId, result.getId());
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        assertEquals(100000L, result.getSaldo());
    }

    @Test
    void fetchEndUserDetail_whenResponseIsNull_throwsRuntimeException() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header(anyString(), anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.empty());

        assertThrows(RuntimeException.class, () -> {
            profileServiceClient.fetchEndUserDetail(testUserId, bearerToken);
        });
    }

    @Test
    void fetchEndUserDetail_whenDataIsNull_throwsRuntimeException() {
        ProfileServiceClient.BaseResponse<ProfileServiceClient.ProfileDetailResponse> baseResponse =
                new ProfileServiceClient.BaseResponse<>();
        baseResponse.setStatus(200);
        baseResponse.setData(null);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header(anyString(), anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(baseResponse));

        assertThrows(RuntimeException.class, () -> {
            profileServiceClient.fetchEndUserDetail(testUserId, bearerToken);
        });
    }

    @Test
    void fetchEndUserDetail_whenWebClientException_throwsRuntimeException() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header(anyString(), anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .thenReturn(Mono.error(WebClientResponseException.create(400, "Bad Request", null, null, null)));

        assertThrows(RuntimeException.class, () -> {
            profileServiceClient.fetchEndUserDetail(testUserId, bearerToken);
        });
    }

    @Test
    void updateSaldo_whenValid_succeeds() {
        Long newSaldo = 200000L;

        when(webClient.put()).thenReturn(requestBodyUriSpec);
        // uri() uses Function<UriBuilder, URI>, not String and UUID separately
        when(requestBodyUriSpec.uri(any(Function.class))).thenReturn(requestBodySpec);
        when(requestBodySpec.header(anyString(), anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(eq(Void.class))).thenReturn(Mono.empty());

        assertDoesNotThrow(() -> {
            profileServiceClient.updateSaldo(testUserId, newSaldo, bearerToken);
        });

        verify(webClient, times(1)).put();
        verify(requestBodyUriSpec, times(1)).uri(any(Function.class));
        verify(requestBodySpec, times(1)).header(anyString(), anyString());
        verify(requestBodySpec, times(1)).bodyValue(any());
        verify(requestHeadersSpec, times(1)).retrieve();
        verify(responseSpec, times(1)).bodyToMono(eq(Void.class));
    }

    @Test
    void updateSaldo_whenWebClientException_throwsRuntimeException() {
        Long newSaldo = 200000L;

        when(webClient.put()).thenReturn(requestBodyUriSpec);
        // uri() uses Function<UriBuilder, URI>, not String and UUID separately
        when(requestBodyUriSpec.uri(any(Function.class))).thenReturn(requestBodySpec);
        when(requestBodySpec.header(anyString(), anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(eq(Void.class)))
                .thenReturn(Mono.error(WebClientResponseException.create(400, "Bad Request", null, null, null)));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            profileServiceClient.updateSaldo(testUserId, newSaldo, bearerToken);
        });
        
        assertTrue(exception.getMessage().contains("Failed to update saldo"));
        verify(webClient, times(1)).put();
    }

    @Test
    void baseResponse_gettersAndSetters_workCorrectly() {
        ProfileServiceClient.BaseResponse<String> response = new ProfileServiceClient.BaseResponse<>();
        
        response.setStatus(200);
        response.setMessage("Success");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setData("test data");

        assertEquals(200, response.getStatus());
        assertEquals("Success", response.getMessage());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals("test data", response.getData());
    }

    @Test
    void profileDetailResponse_gettersAndSetters_workCorrectly() {
        ProfileServiceClient.ProfileDetailResponse response = new ProfileServiceClient.ProfileDetailResponse();
        UUID userId = UUID.randomUUID();

        response.setId(userId);
        response.setUsername("testuser");
        response.setEmail("test@example.com");
        response.setSaldo(100000L);

        assertEquals(userId, response.getId());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());
        assertEquals(100000L, response.getSaldo());
    }
}

