package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.FlightBookingSummaryDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.AccommodationBookingSummaryDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.VehicleRentalBookingSummaryDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.TourPackageBookingSummaryDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.BookingValidationService;
import apap.ti._5.Insurance_2306203873_be.restservice.PolicyRestService;
import apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient;
import apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient;
import apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient;
import apap.ti._5.Insurance_2306203873_be.restclient.TourPackageBookingClient;
import apap.ti._5.Insurance_2306203873_be.restclient.BillServiceClient;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PayPolicySummaryDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/policies")
@Tag(name = "Policies", description = "Policy management endpoints")
public class PolicyRestController {

    @Autowired
    private PolicyRestService policyRestService;

    @Autowired
    private BookingValidationService bookingValidationService;

    @Autowired
    private FlightBookingClient flightBookingClient;

    @Autowired
    private AccommodationBookingClient accommodationBookingClient;

    @Autowired
    private VehicleRentalBookingClient vehicleRentalBookingClient;

    @Autowired
    private TourPackageBookingClient tourPackageBookingClient;

    @Autowired
    private BillServiceClient billServiceClient;

    @PostMapping("/create")
    @Operation(
        summary = "Create new insurance policy",
        description = "Membuat policy insurance baru untuk booking tertentu. " +
                      "Policy akan dibuat dengan status CREATED dan akan memvalidasi booking ke service terkait. " +
                      "Hanya Customer dan Superadmin yang dapat membuat policy.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Policy created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Validation error or invalid booking",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Missing or invalid JWT token",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission to create policy",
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
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Request body untuk membuat policy baru",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = CreatePolicyRequestDTO.class)
        )
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> createPolicy(
            @Valid @RequestBody CreatePolicyRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {

        BaseResponseDTO<PolicyResponseDTO> response = new BaseResponseDTO<>();

        // RBAC: hanya Customer dan Superadmin yang boleh create policy
        if (!hasCustomerRole(authentication) && !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer or superadmin can create policies");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Check validation errors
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
            // Ambil userId dari token
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            if (userIdFromToken == null) {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setMessage("User ID not found in request context");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // Untuk saat ini, baik Customer maupun Superadmin membuat policy untuk dirinya sendiri
            String targetUserId = userIdFromToken.toString();

            // Validasi booking ke service terkait (saat ini hanya FLIGHT yang sudah diimplementasi)
            String authHeader = httpServletRequest.getHeader("Authorization");
            bookingValidationService.validateBooking(
                    requestDTO.getService(),
                    requestDTO.getBookingId(),
                    targetUserId,
                    authHeader
            );

            // Create policy
            PolicyResponseDTO policyResponse = policyRestService.createPolicy(requestDTO, targetUserId);

            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("Policy created successfully");
            response.setTimestamp(new Date());
            response.setData(policyResponse);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error creating policy: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private boolean hasSuperadminRole(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_SUPERADMIN".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCustomerRole(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_CUSTOMER".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasInsuranceProviderRole(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_INSURANCE_PROVIDER".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private String getRoleFromAuthentication(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String authorityStr = authority.getAuthority();
            if (authorityStr.startsWith("ROLE_")) {
                return authorityStr.substring(5); // Remove "ROLE_" prefix
            }
        }
        return null;
    }

    @GetMapping()
    @Operation(
        summary = "Get all policies",
        description = "Mengambil daftar semua policy. " +
                      "Customer hanya melihat policy miliknya sendiri. " +
                      "Superadmin dan Insurance Provider melihat semua policy. " +
                      "Dapat difilter dengan parameter search untuk mencari berdasarkan ID policy.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Policies fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission",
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
        name = "search",
        description = "Search policy by ID (optional)",
        example = "POL-20250115",
        required = false,
        in = ParameterIn.QUERY
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<List<PolicyResponseDTO>>> getAllPolicies(
            @RequestParam(required = false) String search,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {
        BaseResponseDTO<List<PolicyResponseDTO>> response = new BaseResponseDTO<>();
        
        // RBAC: hanya Customer, Insurance Provider, dan Superadmin yang boleh mengakses
        if (!hasCustomerRole(authentication) && 
            !hasInsuranceProviderRole(authentication) && 
            !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer, insurance provider, or superadmin can view policies");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        try {
            // Update expired status sebelum mengambil data (sesuai requirement: setiap kali halaman diakses)
            policyRestService.updateExpiredStatus();
            
            // Extract userId dan role dari request
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            String userId = userIdFromToken != null ? userIdFromToken.toString() : null;
            String role = getRoleFromAuthentication(authentication);
            
            List<PolicyResponseDTO> policies;
            if (search != null) {
                policies = policyRestService.searchPoliciesById(search, userId, role);
            } else {
                policies = policyRestService.getAllPolicies(userId, role);
            }
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Policies fetched successfully");
            response.setTimestamp(new Date());
            response.setData(policies);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching policies: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/count")
    @Operation(
        summary = "Get total policy count",
        description = "Mengambil jumlah total policy. Endpoint ini public dan tidak memerlukan authentication.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Policy count fetched successfully",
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
    public ResponseEntity<BaseResponseDTO<Long>> getPolicyCount() {
        BaseResponseDTO<Long> response = new BaseResponseDTO<>();
        try {
            long count = policyRestService.getPolicyCount();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Policy count fetched successfully");
            response.setTimestamp(new Date());
            response.setData(count);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching policy count: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get policy by ID",
        description = "Mengambil detail policy berdasarkan ID. " +
                      "Customer hanya dapat melihat policy miliknya sendiri. " +
                      "Superadmin dan Insurance Provider dapat melihat semua policy.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Policy fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Policy not found or user does not have access",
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
        name = "id",
        description = "Policy ID",
        example = "POL-20250115-001",
        required = true,
        in = ParameterIn.PATH
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> getPolicyDetail(
            @PathVariable String id,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {
        BaseResponseDTO<PolicyResponseDTO> response = new BaseResponseDTO<>();
        
        // RBAC: hanya Customer, Insurance Provider, dan Superadmin yang boleh mengakses
        if (!hasCustomerRole(authentication) && 
            !hasInsuranceProviderRole(authentication) && 
            !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer, insurance provider, or superadmin can view policy details");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        try {
            // Extract userId dan role dari request
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            String userId = userIdFromToken != null ? userIdFromToken.toString() : null;
            String role = getRoleFromAuthentication(authentication);
            
            PolicyResponseDTO policyResponse = policyRestService.getPolicyById(id, userId, role);
            if (policyResponse == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Policy not found or you don't have access to this policy");
                response.setTimestamp(new Date());
                response.setData(null);
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Policy fetched successfully");
            response.setTimestamp(new Date());
            response.setData(policyResponse);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching policy: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/pay")
    @Operation(
        summary = "Pay policy",
        description = "Memproses pembayaran policy. " +
                      "Endpoint ini akan memeriksa status bill dari Billing Service. " +
                      "Jika bill sudah PAID, policy akan ditandai sebagai PAID. " +
                      "Jika bill masih UNPAID, akan diberikan instruksi untuk melanjutkan pembayaran.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Payment processed successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Validation error",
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
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Request body untuk pay policy",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = PayPolicyRequestDTO.class)
        )
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<PayPolicySummaryDTO>> payPolicy(
            @Valid @RequestBody PayPolicyRequestDTO requestDTO,
            BindingResult bindingResult,
            HttpServletRequest httpServletRequest) {

        BaseResponseDTO<PayPolicySummaryDTO> response = new BaseResponseDTO<>();

        // Check validation errors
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
            // Pay policy (now only checks current status; status PAID will be set by Billing callback)
            PolicyResponseDTO policyResponse = policyRestService.payPolicy(requestDTO);

            if (policyResponse == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Policy not found");
                response.setTimestamp(new Date());
                response.setData(null);

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            // Ambil informasi bill terkait policy ini dari Bill Service (berdasarkan JWT user)
            String authHeader = httpServletRequest.getHeader("Authorization");
            apap.ti._5.Insurance_2306203873_be.restdto.response.bill.BillResponseDTO bill =
                    null;
            try {
                bill = billServiceClient.findBillForPolicy(authHeader, policyResponse.getId());
            } catch (IllegalStateException | IllegalArgumentException ignored) {
                // Jika gagal fetch bill, kita tetap kirim info policy tanpa billId
            }

            String billId = bill != null ? bill.getBillID() : null;
            String billStatus = bill != null ? bill.getStatus() : null;

            PayPolicySummaryDTO summary = PayPolicySummaryDTO.builder()
                    .policyId(policyResponse.getId())
                    .totalPrice(policyResponse.getTotalPrice())
                    .billId(billId)
                    .billStatus(billStatus)
                    .build();

            response.setStatus(HttpStatus.OK.value());
            // Acceptance criteria:
            // - Jika Bill sudah Paid, informasikan bahwa policy sudah dibayar
            // - Jika Bill masih Unpaid, berikan instruksi untuk melanjutkan pembayaran via Billing Service
            boolean billIsPaid = "PAID".equalsIgnoreCase(billStatus) || "Paid".equalsIgnoreCase(billStatus);
            if (billIsPaid || "PAID".equalsIgnoreCase(policyResponse.getStatus())) {
                response.setMessage("Policy is already PAID");
            } else {
                response.setMessage("Bill is still UNPAID. Please continue payment via Billing Service.");
            }
            response.setTimestamp(new Date());
            response.setData(summary);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Error paying policy: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error paying policy: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Proxy endpoint to get flight bookings for dropdown in Create Policy page.
     * For now this simply forwards to flight service and returns a minimal summary.
     */
    @GetMapping("/flight-bookings")
    @Operation(
        summary = "Get flight bookings for policy creation",
        description = "Mengambil daftar flight bookings untuk dropdown di halaman Create Policy. " +
                      "Hanya Customer dan Superadmin yang dapat mengakses.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Flight bookings fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Failed to fetch bookings",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission",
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
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<java.util.List<FlightBookingSummaryDTO>>> getFlightBookingsForPolicy(
            Authentication authentication,
            HttpServletRequest request) {

        BaseResponseDTO<java.util.List<FlightBookingSummaryDTO>> response = new BaseResponseDTO<>();

        // RBAC: hanya Customer dan Superadmin yang boleh mengakses daftar booking untuk create policy
        if (!hasCustomerRole(authentication) && !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer or superadmin can view their bookings for policy creation");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            String authHeader = request.getHeader("Authorization");
            java.util.List<FlightBookingClient.FlightBookingDTO> bookings =
                    flightBookingClient.getAllBookings(authHeader);

            java.util.List<FlightBookingSummaryDTO> summaries = bookings.stream()
                    .map(b -> FlightBookingSummaryDTO.builder()
                            .id(b.getId().toString())
                            .code(b.getFlightId())
                            .status(b.getStatus())
                            .build())
                    .toList();

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Flight bookings fetched successfully");
            response.setTimestamp(new Date());
            response.setData(summaries);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching flight bookings: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Proxy endpoint to get accommodation bookings for dropdown in Create Policy page.
     * For now this simply forwards to accommodation service and returns a minimal summary.
     */
    @GetMapping("/accommodation-bookings")
    @Operation(
        summary = "Get accommodation bookings for policy creation",
        description = "Mengambil daftar accommodation bookings untuk dropdown di halaman Create Policy. " +
                      "Hanya Customer dan Superadmin yang dapat mengakses.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Accommodation bookings fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Failed to fetch bookings",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission",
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
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<java.util.List<AccommodationBookingSummaryDTO>>> getAccommodationBookingsForPolicy(
            Authentication authentication,
            HttpServletRequest request) {

        BaseResponseDTO<java.util.List<AccommodationBookingSummaryDTO>> response = new BaseResponseDTO<>();

        // RBAC: hanya Customer dan Superadmin yang boleh mengakses daftar booking untuk create policy
        if (!hasCustomerRole(authentication) && !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer or superadmin can view their bookings for policy creation");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            String authHeader = request.getHeader("Authorization");
            java.util.List<AccommodationBookingClient.AccommodationBookingDTO> bookings =
                    accommodationBookingClient.getAllBookings(authHeader);

            java.util.List<AccommodationBookingSummaryDTO> summaries = bookings.stream()
                    .map(b -> {
                        // Build display code: propertyName - roomName (or roomTypeName if roomName is null)
                        String code = b.getPropertyName() != null ? b.getPropertyName() : "";
                        if (b.getRoomName() != null && !b.getRoomName().isBlank()) {
                            code += " - " + b.getRoomName();
                        } else if (b.getRoomTypeName() != null && !b.getRoomTypeName().isBlank()) {
                            code += " - " + b.getRoomTypeName();
                        }
                        
                        return AccommodationBookingSummaryDTO.builder()
                                .id(b.getBookingID())
                                .code(code)
                                .status(b.getStatus())
                                .statusName(b.getStatusName())
                                .build();
                    })
                    .toList();

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Accommodation bookings fetched successfully");
            response.setTimestamp(new Date());
            response.setData(summaries);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching accommodation bookings: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Proxy endpoint to get vehicle rental bookings for dropdown in Create Policy page.
     * For now this simply forwards to vehicle rental service and returns a minimal summary.
     */
    @GetMapping("/vehicle-rental-bookings")
    @Operation(
        summary = "Get vehicle rental bookings for policy creation",
        description = "Mengambil daftar vehicle rental bookings untuk dropdown di halaman Create Policy. " +
                      "Hanya Customer dan Superadmin yang dapat mengakses.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Vehicle rental bookings fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Failed to fetch bookings",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission",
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
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<java.util.List<VehicleRentalBookingSummaryDTO>>> getVehicleRentalBookingsForPolicy(
            Authentication authentication,
            HttpServletRequest request) {

        BaseResponseDTO<java.util.List<VehicleRentalBookingSummaryDTO>> response = new BaseResponseDTO<>();

        // RBAC: hanya Customer dan Superadmin yang boleh mengakses daftar booking untuk create policy
        if (!hasCustomerRole(authentication) && !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer or superadmin can view their bookings for policy creation");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            String authHeader = request.getHeader("Authorization");
            java.util.List<VehicleRentalBookingClient.VehicleRentalBookingDTO> bookings =
                    vehicleRentalBookingClient.getAllBookings(authHeader);

            java.util.List<VehicleRentalBookingSummaryDTO> summaries = bookings.stream()
                    .map(b -> {
                        // Build display code: vehicleId or vehicle info (brand - model) if available
                        String code = b.getVehicleId() != null ? b.getVehicleId() : "";
                        if (b.getVehicle() != null) {
                            String brand = b.getVehicle().getBrand() != null ? b.getVehicle().getBrand() : "";
                            String model = b.getVehicle().getModel() != null ? b.getVehicle().getModel() : "";
                            if (!brand.isEmpty() || !model.isEmpty()) {
                                code = (brand + " " + model).trim();
                            }
                        }
                        if (code.isEmpty()) {
                            code = b.getId(); // Fallback to booking ID
                        }
                        
                        return VehicleRentalBookingSummaryDTO.builder()
                                .id(b.getId())
                                .code(code)
                                .status(b.getStatus())
                                .statusName(b.getStatus() != null ? b.getStatus() : "")
                                .build();
                    })
                    .toList();

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Vehicle rental bookings fetched successfully");
            response.setTimestamp(new Date());
            response.setData(summaries);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching vehicle rental bookings: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Proxy endpoint to get tour package bookings for dropdown in Create Policy page.
     * For now this simply forwards to tour package service and returns a minimal summary.
     */
    @GetMapping("/tour-package-bookings")
    @Operation(
        summary = "Get tour package bookings for policy creation",
        description = "Mengambil daftar tour package bookings untuk dropdown di halaman Create Policy. " +
                      "Hanya Customer dan Superadmin yang dapat mengakses.",
        tags = {"Policies"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Tour package bookings fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Failed to fetch bookings",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission",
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
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<java.util.List<TourPackageBookingSummaryDTO>>> getTourPackageBookingsForPolicy(
            Authentication authentication,
            HttpServletRequest request) {

        BaseResponseDTO<java.util.List<TourPackageBookingSummaryDTO>> response = new BaseResponseDTO<>();

        // RBAC: hanya Customer dan Superadmin yang boleh mengakses daftar booking untuk create policy
        if (!hasCustomerRole(authentication) && !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer or superadmin can view their bookings for policy creation");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            String authHeader = request.getHeader("Authorization");
            java.util.List<TourPackageBookingClient.TourPackageBookingDTO> packages =
                    tourPackageBookingClient.getAllBookings(authHeader);

            java.util.List<TourPackageBookingSummaryDTO> summaries = packages.stream()
                    .map(pkg -> {
                        // Build display code: packageName
                        String code = pkg.getPackageName() != null ? pkg.getPackageName() : pkg.getId();
                        
                        return TourPackageBookingSummaryDTO.builder()
                                .id(pkg.getId())
                                .code(code)
                                .status(pkg.getStatus())
                                .statusName(pkg.getStatus() != null ? pkg.getStatus() : "")
                                .build();
                    })
                    .toList();

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Tour package bookings fetched successfully");
            response.setTimestamp(new Date());
            response.setData(summaries);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching tour package bookings: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

