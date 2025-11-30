package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.CreateClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.ProcessClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.ClaimRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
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
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/claims")
@Tag(name = "Claims", description = "Claim management endpoints")
public class ClaimRestController {

    @Autowired
    private ClaimRestService claimRestService;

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

    @PostMapping("/create")
    @Operation(
        summary = "Create new claim",
        description = "Membuat claim baru untuk ordered plan. Hanya Customer dan Superadmin yang dapat membuat claim.",
        tags = {"Claims"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Claim created successfully",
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
            responseCode = "403",
            description = "Forbidden - User does not have permission to create claims",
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
        description = "Request body untuk membuat claim",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = CreateClaimRequestDTO.class)
        )
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> createClaim(
            @Valid @RequestBody CreateClaimRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {

        BaseResponseDTO<ClaimResponseDTO> response = new BaseResponseDTO<>();

        // RBAC: hanya Customer dan Superadmin yang boleh create claim
        if (!hasCustomerRole(authentication) && !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer or superadmin can create claims");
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
            // Extract userId dan role dari request
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            String userId = userIdFromToken != null ? userIdFromToken.toString() : null;
            String role = getRoleFromAuthentication(authentication);

            // Create claim
            ClaimResponseDTO claimResponse = claimRestService.createClaim(requestDTO, userId, role);

            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("Claim created successfully");
            response.setTimestamp(new Date());
            response.setData(claimResponse);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Error creating claim: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error creating claim: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @GetMapping()
    @Operation(
        summary = "Get all claims",
        description = "Mengambil daftar semua claims. Hanya Superadmin dan Insurance Provider yang dapat mengakses.",
        tags = {"Claims"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Claims fetched successfully",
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
        name = "status",
        description = "Filter by status (PENDING, ACCEPTED, REJECTED) - optional",
        example = "PENDING",
        required = false,
        in = ParameterIn.QUERY
    )
    @Parameter(
        name = "insurancePlanId",
        description = "Filter by insurance plan ID - optional",
        example = "PLAN-001",
        required = false,
        in = ParameterIn.QUERY
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<List<ClaimResponseDTO>>> getAllClaims(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String insurancePlanId,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {
        BaseResponseDTO<List<ClaimResponseDTO>> response = new BaseResponseDTO<>();
        
        // RBAC: hanya Superadmin dan Insurance Provider yang boleh mengakses
        if (!hasSuperadminRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin or insurance provider can view claims");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        try {
            // Extract userId dan role dari request
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            String userId = userIdFromToken != null ? userIdFromToken.toString() : null;
            String role = getRoleFromAuthentication(authentication);
            
            List<ClaimResponseDTO> claims = claimRestService.getAllClaims(status, insurancePlanId, userId, role);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Claims fetched successfully");
            response.setTimestamp(new Date());
            response.setData(claims);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching claims: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/process")
    @Operation(
        summary = "Process claim",
        description = "Memproses claim (accept atau reject). Hanya Superadmin dan Insurance Provider yang dapat memproses claim.",
        tags = {"Claims"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Claim processed successfully",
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
            responseCode = "403",
            description = "Forbidden - User does not have permission to process claims",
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
        description = "Request body untuk process claim",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ProcessClaimRequestDTO.class)
        )
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> processClaim(
            @Valid @RequestBody ProcessClaimRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {

        BaseResponseDTO<ClaimResponseDTO> response = new BaseResponseDTO<>();

        // RBAC: hanya Superadmin dan Insurance Provider yang boleh process claim
        if (!hasSuperadminRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin or insurance provider can process claims");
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
            // Extract userId dan role dari request
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            String userId = userIdFromToken != null ? userIdFromToken.toString() : null;
            String role = getRoleFromAuthentication(authentication);

            // Process claim
                ClaimResponseDTO claimResponse = claimRestService.processClaim(requestDTO, userId, role);

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Claim processed successfully");
            response.setTimestamp(new Date());
            response.setData(claimResponse);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Error processing claim: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error processing claim: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get claim by ID",
        description = "Mengambil detail claim berdasarkan ID.",
        tags = {"Claims"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Claim fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Claim not found",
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
        description = "Claim ID",
        example = "CLM-20250115-001",
        required = true,
        in = ParameterIn.PATH
    )
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> getClaimById(@PathVariable String id) {
        BaseResponseDTO<ClaimResponseDTO> response = new BaseResponseDTO<>();
        try {
            ClaimResponseDTO claimResponse = claimRestService.getClaimById(id);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Claim fetched successfully");
            response.setTimestamp(new Date());
            response.setData(claimResponse);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage("Claim not found: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching claim: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/count")
    @Operation(
        summary = "Get total claim count",
        description = "Mengambil jumlah total claims. Endpoint ini public dan tidak memerlukan authentication.",
        tags = {"Claims"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Claim count fetched successfully",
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
    public ResponseEntity<BaseResponseDTO<Long>> getClaimCount() {
        BaseResponseDTO<Long> response = new BaseResponseDTO<>();
        try {
            long count = claimRestService.getClaimCount();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Claim count fetched successfully");
            response.setTimestamp(new Date());
            response.setData(count);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching claim count: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
