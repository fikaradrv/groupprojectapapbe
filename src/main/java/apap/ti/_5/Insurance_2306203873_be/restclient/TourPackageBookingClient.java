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

@Component
public class TourPackageBookingClient implements BookingValidator {

    private final RestTemplate restTemplate;

    @Value("${tour-package.service.base-url}")
    private String tourPackageServiceBaseUrl;

    @Autowired
    private JwtValidationService jwtValidationService;

    public TourPackageBookingClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public ServiceEnum getSupportedService() {
        return ServiceEnum.TOUR_PACKAGE;
    }

    /**
     * Validate that a given package ID exists in Tour Package Service.
     * Ownership validation by userId can be added later if/when exposed by Tour Package service.
     */
    @Override
    public void validate(String packageIdString,
                         String userId,
                         String authorization) {

        if (packageIdString == null || packageIdString.isBlank()) {
            throw new IllegalArgumentException("Package ID must not be empty");
        }

        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authorization token is required to validate package");
        }

        String url = tourPackageServiceBaseUrl + "/package/" + packageIdString;

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<TourPackageResponseDTO> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, TourPackageResponseDTO.class);

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                throw new IllegalArgumentException("Package not found in tour package service");
            }

            // Additional validation can be added here if needed (status, dates, etc.)

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to validate package with tour package service: " + ex.getMessage());
        }
    }

    /**
     * Minimal representation of TourPackageResponseDTO from tour package service.
     * Matches TourPackageResponseDTO structure from tour package service.
     */
    @Data
    public static class TourPackageBookingDTO {
        private String id; // PKG-20241130-001 format
        private String userId;
        private String packageName;
        private Integer quota;
        private Long price;
        private String status; // Pending, Processed, Paid, etc.
        private java.time.LocalDateTime startDate;
        private java.time.LocalDateTime endDate;
    }

    /**
     * Response DTO from tour package service (for validation).
     */
    @Data
    private static class TourPackageResponseDTO {
        private String id;
        private String userId;
        private String packageName;
        private Integer quota;
        private Long price;
        private String status;
        private java.time.LocalDateTime startDate;
        private java.time.LocalDateTime endDate;
    }

    /**
     * Fetch all packages for the current user from tour package service.
     * Extracts userId from JWT token and filters packages by userId.
     * For now this is used by FE to populate booking dropdown.
     */
    public List<TourPackageBookingDTO> getAllBookings(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authorization token is required to fetch packages");
        }

        // Extract userId from JWT token by validating it
        String token = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;
        apap.ti._5.Insurance_2306203873_be.restdto.response.auth.ValidateTokenResponseDTO tokenData = 
                jwtValidationService.validateToken(token);
        if (tokenData == null || tokenData.getId() == null) {
            throw new IllegalArgumentException("Failed to extract user ID from JWT token");
        }
        String userId = tokenData.getId().toString();

        // Use existing endpoint GET /package (returns all packages)
        String url = tourPackageServiceBaseUrl + "/package";

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            // Get all packages from the endpoint
            ResponseEntity<List<TourPackageResponseDTO>> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity,
                            new ParameterizedTypeReference<>() {});

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                throw new IllegalArgumentException("Failed to fetch packages from tour package service");
            }

            // Filter packages by userId (since endpoint doesn't filter by customer)
            List<TourPackageResponseDTO> allPackages = response.getBody();
            return allPackages.stream()
                    .filter(pkg -> userId.equals(pkg.getUserId()))
                    .map(pkg -> {
                        TourPackageBookingDTO dto = new TourPackageBookingDTO();
                        dto.setId(pkg.getId());
                        dto.setUserId(pkg.getUserId());
                        dto.setPackageName(pkg.getPackageName());
                        dto.setQuota(pkg.getQuota());
                        dto.setPrice(pkg.getPrice());
                        dto.setStatus(pkg.getStatus());
                        dto.setStartDate(pkg.getStartDate());
                        dto.setEndDate(pkg.getEndDate());
                        return dto;
                    })
                    .toList();

        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Failed to fetch packages from tour package service: " + ex.getMessage());
        }
    }
}

