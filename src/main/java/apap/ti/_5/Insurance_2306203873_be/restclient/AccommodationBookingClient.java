package apap.ti._5.Insurance_2306203873_be.restclient;

import apap.ti._5.Insurance_2306203873_be.booking.BookingValidator;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.security.JwtValidationService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@Component
public class AccommodationBookingClient implements BookingValidator {

    private final RestTemplate restTemplate;

    @Value("${accommodation.service.base-url}")
    private String accommodationServiceBaseUrl;

    @Autowired
    private JwtValidationService jwtValidationService;

    public AccommodationBookingClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public ServiceEnum getSupportedService() {
        return ServiceEnum.ACCOMMODATION;
    }

    /**
     * Validate that a given booking ID exists in Accommodation Service.
     * Ownership validation by userId can be added later if/when exposed by Accommodation service.
     */
    @Override
    public void validate(String bookingIdString,
                         String userId,
                         String authorization) {

        UUID bookingId;
        try {
            bookingId = UUID.fromString(bookingIdString);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Booking ID must be a valid UUID");
        }

        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authorization token is required to validate booking");
        }

        String url = accommodationServiceBaseUrl + "/api/bookings/" + bookingId;

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<AccommodationBaseResponse<AccommodationBookingDTO>> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity,
                            new ParameterizedTypeReference<>() {});

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getData() == null) {
                throw new IllegalArgumentException("Booking not found in accommodation service");
            }

            // Additional validation can be added here if needed (status, dates, etc.)

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to validate booking with accommodation service: " + ex.getMessage());
        }
    }

    @Data
    private static class AccommodationBaseResponse<T> {
        private Integer status;
        private String message;
        private String timestamp;
        private T data;
    }

    /**
     * Minimal representation of BookingResponseDTO from accommodation service.
     * Extend this if we need more fields in the future.
     */
    @Data
    public static class AccommodationBookingDTO {
        private String bookingID;
        private Integer status;
        private String statusName;
        private String propertyName;
        private String roomTypeName;
        private String roomName;
    }

    /**
     * Fetch all bookings for the current user from accommodation service.
     * Extracts userId from JWT token and calls /api/bookings/customer/{customerId}
     * For now this is used by FE to populate booking dropdown.
     */
    public List<AccommodationBookingDTO> getAllBookings(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authorization token is required to fetch bookings");
        }

        // Extract userId from JWT token by validating it
        String token = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;
        apap.ti._5.Insurance_2306203873_be.restdto.response.auth.ValidateTokenResponseDTO tokenData = 
                jwtValidationService.validateToken(token);
        if (tokenData == null || tokenData.getId() == null) {
            throw new IllegalArgumentException("Failed to extract user ID from JWT token");
        }
        String userId = tokenData.getId().toString();

        String url = accommodationServiceBaseUrl + "/api/bookings/customer/" + userId;

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<AccommodationBaseResponse<List<AccommodationBookingDTO>>> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity,
                            new ParameterizedTypeReference<>() {});

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getData() == null) {
                throw new IllegalArgumentException("Failed to fetch bookings from accommodation service");
            }

            return response.getBody().getData();

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to fetch bookings from accommodation service: " + ex.getMessage());
        }
    }
}

