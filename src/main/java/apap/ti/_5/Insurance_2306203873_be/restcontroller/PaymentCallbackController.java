package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.payment.PaymentCallbackRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import apap.ti._5.Insurance_2306203873_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.restservice.OrderedPlanRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/insurance/payment")
@Tag(name = "Payment Callback", description = "Payment callback endpoints (called by Billing Service)")
public class PaymentCallbackController {

    private final PolicyRepository policyRepository;
    private final OrderedPlanRepository orderedPlanRepository;
    private final OrderedPlanRestService orderedPlanRestService;

    @Value("${ACCOMMODATION_API_KEY:bill-service-secret-key-12345}")
    private String accommodationApiKey;

    public PaymentCallbackController(
            PolicyRepository policyRepository,
            OrderedPlanRepository orderedPlanRepository,
            OrderedPlanRestService orderedPlanRestService
    ) {
        this.policyRepository = policyRepository;
        this.orderedPlanRepository = orderedPlanRepository;
        this.orderedPlanRestService = orderedPlanRestService;
    }

    /**
     * Endpoint yang dipanggil oleh Bill Service ketika pembayaran untuk policy Insurance berhasil.
     * Path ini harus konsisten dengan konfigurasi di Bill Service:
     *   /api/insurance/payment/callback
     *
     * Authentication: API KEY (X-API-Key header)
     */
    @PostMapping("/callback")
    @Operation(
        summary = "Handle payment callback from Billing Service",
        description = "Endpoint yang dipanggil oleh Billing Service ketika pembayaran untuk policy berhasil. " +
                      "Mengupdate status policy dan ordered plans menjadi PAID. " +
                      "Tidak dapat dipanggil untuk policy yang sudah EXPIRED. " +
                      "Menggunakan API Key authentication (X-API-Key header), bukan JWT.",
        tags = {"Payment Callback"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Payment callback processed successfully - Policy marked as PAID",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Validation error, unsupported status, or expired policy",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing API Key",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Policy not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal Server Error",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        )
    })
    @Parameter(
        name = "X-API-Key",
        description = "API Key for authentication (in header)",
        example = "bill-service-secret-key-12345",
        required = true,
        in = ParameterIn.HEADER
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Request body dari Billing Service dengan status PAID",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = PaymentCallbackRequestDTO.class)
        )
    )
    public ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> handlePaymentCallback(
            @RequestHeader(value = "X-API-Key", required = false) String apiKeyHeader,
            @Valid @RequestBody PaymentCallbackRequestDTO request,
            BindingResult bindingResult
    ) {
        BaseResponseDTO<PolicyResponseDTO> response = new BaseResponseDTO<>();

        // Validate API Key
        if (apiKeyHeader == null || apiKeyHeader.isBlank() || !apiKeyHeader.equals(accommodationApiKey)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setMessage("Unauthorized: Invalid API Key");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Validate body
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }

            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Validation failed: " + errors.toString());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            // Hanya proses status PAID sesuai acceptance criteria
            if (!"PAID".equalsIgnoreCase(request.getStatus())) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.setMessage("Unsupported status in payment callback: " + request.getStatus());
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            String policyId = request.getServiceReferenceId();
            Policy policy = policyRepository.findById(policyId).orElse(null);
            if (policy == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Policy not found for id: " + policyId);
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            // Acceptance criteria: tidak dapat dipanggil untuk Policy yang berstatus Expired
            if ("EXPIRED".equalsIgnoreCase(policy.getStatus())) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.setMessage("Cannot apply payment callback for expired policy");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            // Update Policy dan OrderedPlan menjadi PAID
            policy.setStatus("PAID");

            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
            for (OrderedPlan orderedPlan : orderedPlans) {
                orderedPlan.setStatus("PAID");
            }

            // Persist changes
            policyRepository.save(policy);
            orderedPlanRepository.saveAll(orderedPlans);

            // Map ke PolicyResponseDTO (reuse mapper dari OrderedPlanRestService)
            List<apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO> orderedPlanDTOs =
                    new ArrayList<>();
            for (OrderedPlan orderedPlan : orderedPlans) {
                orderedPlanDTOs.add(orderedPlanRestService.mapToResponseDTO(orderedPlan));
            }

            PolicyResponseDTO policyDTO = PolicyResponseDTO.builder()
                    .id(policy.getId())
                    .userId(policy.getUserId())
                    .bookingId(policy.getBookingId())
                    .service(policy.getService())
                    .startDate(policy.getStartDate())
                    .status(policy.getStatus())
                    .totalPrice(policy.getTotalPrice())
                    .totalCoverage(policy.getTotalCoverage())
                    .planAmount(orderedPlans.size())
                    .orderedPlans(orderedPlanDTOs)
                    .createdAt(policy.getCreatedAt())
                    .updatedAt(policy.getUpdatedAt())
                    .build();

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Policy marked as PAID from payment callback");
            response.setTimestamp(new Date());
            response.setData(policyDTO);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error processing payment callback: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}


