package apap.ti._5.Insurance_2306203873_be.restclient;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Component
public class ProfileServiceClient {

    @Value("${profile.service.base-url:http://localhost:8083/api/profile}")
    private String profileServiceBaseUrl;

    private WebClient webClient;

    private static final ParameterizedTypeReference<BaseResponse<ProfileDetailResponse>> PROFILE_DETAIL_TYPE =
            new ParameterizedTypeReference<>() {};

    @PostConstruct
    public void initWebClient() {
        this.webClient = WebClient.builder()
                .baseUrl(profileServiceBaseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public ProfileDetailResponse fetchEndUserDetail(UUID userId, String bearerToken) {
        try {
            BaseResponse<ProfileDetailResponse> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/detail")
                            .queryParam("id", userId)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .retrieve()
                    .bodyToMono(PROFILE_DETAIL_TYPE)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            if (response == null || response.getData() == null) {
                throw new RuntimeException("Failed to fetch profile detail");
            }
            return response.getData();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Profile service error: " + e.getResponseBodyAsString(), e);
        }
    }

    public void updateSaldo(UUID userId, Long newSaldo, String bearerToken) {
        try {
            Map<String, Object> payload = Map.of("saldo", newSaldo);
            webClient.put()
                    .uri(uriBuilder -> uriBuilder.path("/update/{id}").build(userId))
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Failed to update saldo: " + e.getResponseBodyAsString(), e);
        }
    }

    public static class ProfileDetailResponse {
        private UUID id;
        private String username;
        private String email;
        private Long saldo;

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Long getSaldo() {
            return saldo;
        }

        public void setSaldo(Long saldo) {
            this.saldo = saldo;
        }
    }

    public static class BaseResponse<T> {
        private int status;
        private String message;
        private String timestamp;
        private T data;

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }
    }
}

