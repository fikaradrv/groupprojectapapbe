package apap.ti._5.Insurance_2306203873_be.restclient;

import apap.ti._5.Insurance_2306203873_be.booking.BookingValidator;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@Component
public class FlightBookingClient implements BookingValidator {

    private final RestTemplate restTemplate;

    @Value("${flight.service.base-url}")
    private String flightServiceBaseUrl;

    public FlightBookingClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public ServiceEnum getSupportedService() {
        return ServiceEnum.FLIGHT;
    }

    /**
     * Validate that a given booking ID exists in Flight Service.
     * Ownership validation by userId can be added later if/when exposed by Flight service.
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

        String url = flightServiceBaseUrl + "/api/bookings/" + bookingId + "/detail";

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<FlightBaseResponse<FlightBookingDTO>> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity,
                            new org.springframework.core.ParameterizedTypeReference<>() {});

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getData() == null) {
                throw new IllegalArgumentException("Booking not found in flight service");
            }

            // Additional validation can be added here if needed (status, dates, etc.)

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to validate booking with flight service: " + ex.getMessage());
        }
    }

    @Data
    private static class FlightBaseResponse<T> {
        private Integer status;
        private String message;
        private String timestamp;
        private T data;
    }

    /**
     * Minimal representation of BookingResponseDTO from flight service.
     * Extend this if we need more fields in the future.
     */
    @Data
    public static class FlightBookingDTO {
        private UUID id;
        private String flightId;
        private Integer status;
    }

    /**
     * Fetch all active bookings from flight service.
     * For now this is used by FE to populate booking dropdown.
     */
    public List<FlightBookingDTO> getAllBookings(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authorization token is required to fetch bookings");
        }

        String url = flightServiceBaseUrl + "/api/bookings/all";

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<FlightBaseResponse<List<FlightBookingDTO>>> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity,
                            new org.springframework.core.ParameterizedTypeReference<>() {});

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getData() == null) {
                throw new IllegalArgumentException("Failed to fetch bookings from flight service");
            }

            return response.getBody().getData();

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to fetch bookings from flight service: " + ex.getMessage());
        }
    }
}


