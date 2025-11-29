package apap.ti._5.Insurance_2306203873_be.restclient;

import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.bill.CreateBillRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.bill.BillResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Component
public class BillServiceClient {

    private final RestTemplate restTemplate;

    @Value("${accommodation.service.base-url}")
    private String accommodationServiceBaseUrl;

    @Value("${ACCOMMODATION_API_KEY:bill-service-secret-key-12345}")
    private String accommodationApiKey;

    public BillServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Create a bill in the accommodation/bill service for a given policy.
     * - customerID: userId that owns the policy
     * - serviceName: "Insurance"
     * - serviceReferenceId: policyId
     * - amount: totalPrice of the policy
     */
    public BillResponseDTO createBillForPolicy(Policy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Policy cannot be null when creating bill");
        }

        CreateBillRequestDTO request = new CreateBillRequestDTO();
        request.setCustomerID(policy.getUserId());
        request.setServiceName("Insurance");
        request.setServiceReferenceId(policy.getId());
        request.setDescription("Payment for insurance policy " + policy.getId());
        request.setAmount(policy.getTotalPrice() != null ? policy.getTotalPrice().longValue() : 0L);
        request.setDueDate(LocalDateTime.now().plusDays(7));

        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalStateException("Policy total price must be greater than 0 to create bill");
        }

        String url = accommodationServiceBaseUrl + "/api/bill/create";

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", accommodationApiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CreateBillRequestDTO> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<BaseResponseDTO<BillResponseDTO>> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.POST,
                            entity,
                            new ParameterizedTypeReference<BaseResponseDTO<BillResponseDTO>>() {}
                    );

            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null
                    && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            String message = response.getBody() != null
                    ? response.getBody().getMessage()
                    : "Unknown error";
            throw new IllegalStateException("Failed to create bill: " + message);

        } catch (RestClientException ex) {
            throw new IllegalStateException("Failed to call bill service: " + ex.getMessage(), ex);
        }
    }

    /**
     * Get all bills for current customer (based on JWT token) and filter by service + referenceId.
     * This uses the customer endpoint in Bill Service: GET /api/bill/customer.
     */
    public BillResponseDTO findBillForPolicy(String authorizationHeader, String policyId) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new IllegalArgumentException("Authorization header is required to fetch customer bills");
        }

        String url = accommodationServiceBaseUrl + "/api/bill/customer";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authorizationHeader);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<BaseResponseDTO<java.util.List<BillResponseDTO>>> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            entity,
                            new ParameterizedTypeReference<BaseResponseDTO<java.util.List<BillResponseDTO>>>() {}
                    );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Failed to fetch bills from Bill Service");
            }

            java.util.List<BillResponseDTO> bills = response.getBody().getData();
            if (bills == null) {
                return null;
            }

            // Cari bill dengan serviceName = "Insurance" dan serviceReferenceId = policyId
            return bills.stream()
                    .filter(b -> "Insurance".equalsIgnoreCase(b.getServiceName())
                            && policyId.equals(b.getServiceReferenceId()))
                    .findFirst()
                    .orElse(null);

        } catch (RestClientException ex) {
            throw new IllegalStateException("Failed to call bill service: " + ex.getMessage(), ex);
        }
    }
}

