package apap.ti._5.Insurance_2306203873_be.restclient;

import apap.ti._5.Insurance_2306203873_be.booking.BookingValidator;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import lombok.Data;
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

@Component
public class VehicleRentalBookingClient implements BookingValidator {

    private final RestTemplate restTemplate;

    @Value("${vehicle-rental.service.base-url}")
    private String vehicleRentalServiceBaseUrl;

    public VehicleRentalBookingClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public ServiceEnum getSupportedService() {
        return ServiceEnum.RENTALS;
    }

    /**
     * Validate that a given booking ID exists in Vehicle Rental Service.
     * Ownership validation by userId can be added later if/when exposed by Vehicle Rental service.
     */
    @Override
    public void validate(String bookingIdString,
                         String userId,
                         String authorization) {

        if (bookingIdString == null || bookingIdString.isBlank()) {
            throw new IllegalArgumentException("Booking ID must not be empty");
        }

        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authorization token is required to validate booking");
        }

        String url = vehicleRentalServiceBaseUrl + "/api/bookings/" + bookingIdString;

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<VehicleRentalBaseResponse<VehicleRentalBookingDTO>> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity,
                            new ParameterizedTypeReference<>() {});

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getData() == null) {
                throw new IllegalArgumentException("Booking not found in vehicle rental service");
            }

            // Additional validation can be added here if needed (status, dates, etc.)

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to validate booking with vehicle rental service: " + ex.getMessage());
        }
    }

    @Data
    private static class VehicleRentalBaseResponse<T> {
        private Integer status;
        private String message;
        private java.time.OffsetDateTime timestamp;
        private T data;
    }

    /**
     * Minimal representation of RentalBooking from vehicle rental service.
     * Matches BookingListItem structure from vehicle rental service.
     */
    @Data
    public static class VehicleRentalBookingDTO {
        private String id; // VR000001 format
        private String vehicleId;
        private String status; // UPCOMING, ONGOING, DONE
        private String pickUpLocation;
        private String dropOffLocation;
        private java.time.LocalDateTime pickUpTime;
        private java.time.LocalDateTime dropOffTime;
        private Double totalPrice;
        private VehicleInfo vehicle; // Nested vehicle info
        
        @Data
        public static class VehicleInfo {
            private String id;
            private String brand;
            private String model;
            private String type;
        }
    }

    /**
     * Fetch all bookings for the current user from vehicle rental service.
     * Calls /api/bookings endpoint which should return bookings filtered by customer from JWT.
     * For now this is used by FE to populate booking dropdown.
     */
    public List<VehicleRentalBookingDTO> getAllBookings(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authorization token is required to fetch bookings");
        }

        // Vehicle rental service endpoint: /api/bookings
        // Backend should filter by customer based on JWT token
        String url = vehicleRentalServiceBaseUrl + "/api/bookings";

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<VehicleRentalBaseResponse<List<VehicleRentalBookingDTO>>> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity,
                            new ParameterizedTypeReference<>() {});

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getData() == null) {
                throw new IllegalArgumentException("Failed to fetch bookings from vehicle rental service");
            }

            // Filter bookings by customer ID if needed (when vehicle rental service adds customerId field)
            // For now, return all bookings (backend should handle filtering)
            return response.getBody().getData();

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to fetch bookings from vehicle rental service: " + ex.getMessage());
        }
    }
}

