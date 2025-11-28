package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.FlightBookingSummaryDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.BookingValidationService;
import apap.ti._5.Insurance_2306203873_be.restservice.PolicyRestService;
import apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient;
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
public class PolicyRestController {

    @Autowired
    private PolicyRestService policyRestService;

    @Autowired
    private BookingValidationService bookingValidationService;

    @Autowired
    private FlightBookingClient flightBookingClient;

    @PostMapping("/create")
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
    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<PolicyResponseDTO>>> getAllPolicies(
            @RequestParam(required = false) String search) {
        BaseResponseDTO<List<PolicyResponseDTO>> response = new BaseResponseDTO<>();
        try {
            // Update expired status sebelum mengambil data (sesuai requirement: setiap kali halaman diakses)
            policyRestService.updateExpiredStatus();
            
            List<PolicyResponseDTO> policies;
            if (search != null) {
                policies = policyRestService.searchPoliciesById(search);
            } else {
                policies = policyRestService.getAllPolicies();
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
    public ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> getPolicyDetail(@PathVariable String id) {
        BaseResponseDTO<PolicyResponseDTO> response = new BaseResponseDTO<>();
        PolicyResponseDTO policyResponse = policyRestService.getPolicyById(id);
        if (policyResponse == null) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage("Policy not found");
            response.setTimestamp(new Date());
            response.setData(null);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Policy fetched successfully");
        response.setTimestamp(new Date());
        response.setData(policyResponse);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/pay")
    public ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> payPolicy(
            @Valid @RequestBody PayPolicyRequestDTO requestDTO,
            BindingResult bindingResult) {

        BaseResponseDTO<PolicyResponseDTO> response = new BaseResponseDTO<>();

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
            // Pay policy
            PolicyResponseDTO policyResponse = policyRestService.payPolicy(requestDTO);

            if (policyResponse == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Policy not found");
                response.setTimestamp(new Date());
                response.setData(null);

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Policy paid successfully");
            response.setTimestamp(new Date());
            response.setData(policyResponse);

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
}

