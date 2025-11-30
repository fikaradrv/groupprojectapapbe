package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.CreateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.UpdateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.DeleteInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.insuranceplan.InsurancePlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.InsurancePlanRestService;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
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
@RequestMapping("/api/insuranceplans")
@Tag(name = "Insurance Plans", description = "Insurance plan management endpoints")
public class InsurancePlanRestController {
    @Autowired
    private InsurancePlanRestService insurancePlanRestService;

    @GetMapping()
    @Operation(
        summary = "Get all insurance plans",
        description = "Mengambil daftar semua insurance plans. Superadmin dan Customer melihat semua plans. " +
                      "Insurance Provider hanya melihat plans miliknya sendiri. Dapat difilter dengan parameter search.",
        tags = {"Insurance Plans"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Insurance plans fetched successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - User ID not found",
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
        description = "Search insurance plan by ID (optional)",
        example = "PLAN-001",
        required = false,
        in = ParameterIn.QUERY
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<List<InsurancePlanResponseDTO>>> getAllInsurancePlans(
            @RequestParam(required = false) String search,
            Authentication authentication,
            HttpServletRequest request) {
        BaseResponseDTO<List<InsurancePlanResponseDTO>> response = new BaseResponseDTO<>();
        
        // RBAC: Superadmin dan Customer bisa get all, Insurance Provider hanya get by providerId
        if (!hasSuperadminRole(authentication) && !hasCustomerRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin, customer, or insurance provider can view insurance plans");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        try {
            List<InsurancePlanResponseDTO> insurancePlans;
            
            // Jika Insurance Provider, hanya tampilkan insurance plans miliknya
            if (hasInsuranceProviderRole(authentication) && !hasSuperadminRole(authentication)) {
                UUID userId = (UUID) request.getAttribute("userId");
                if (userId == null) {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setMessage("User ID not found in request context");
                    response.setTimestamp(new Date());
                    response.setData(null);
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
                }
                String providerId = userId.toString();
                if (search != null) {
                    // Untuk search, filter dulu by providerId, lalu filter by search term
                    List<InsurancePlanResponseDTO> allProviderPlans = insurancePlanRestService.getAllInsurancePlansByProviderId(providerId);
                    insurancePlans = new java.util.ArrayList<>();
                    for (InsurancePlanResponseDTO plan : allProviderPlans) {
                        if (plan.getId().toLowerCase().contains(search.toLowerCase())) {
                            insurancePlans.add(plan);
                        }
                    }
                } else {
                    insurancePlans = insurancePlanRestService.getAllInsurancePlansByProviderId(providerId);
                }
            } else {
                // Superadmin dan Customer: get all
                if (search != null) {
                    insurancePlans = insurancePlanRestService.searchInsurancePlansById(search);
                } else {
                    insurancePlans = insurancePlanRestService.getAllInsurancePlans();
                }
            }
            
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Insurance plans fetched successfully");
            response.setTimestamp(new Date());
            response.setData(insurancePlans);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching insurance plans: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/count")
    @Operation(
        summary = "Get total insurance plan count",
        description = "Mengambil jumlah total insurance plans. Endpoint ini public dan tidak memerlukan authentication.",
        tags = {"Insurance Plans"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Insurance plan count fetched successfully",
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
    public ResponseEntity<BaseResponseDTO<Long>> getInsurancePlanCount() {
        BaseResponseDTO<Long> response = new BaseResponseDTO<>();
        try {
            long count = insurancePlanRestService.getInsurancePlanCount();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Insurance plan count fetched successfully");
            response.setTimestamp(new Date());
            response.setData(count);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching insurance plan count: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/service/{service}")
    @Operation(
        summary = "Get insurance plans by service",
        description = "Mengambil daftar insurance plans berdasarkan jenis service (FLIGHT, ACCOMMODATION, RENTALS, TOUR_PACKAGE).",
        tags = {"Insurance Plans"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Insurance plans fetched successfully",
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
        name = "service",
        description = "Service type (FLIGHT, ACCOMMODATION, RENTALS, TOUR_PACKAGE)",
        example = "FLIGHT",
        required = true,
        in = ParameterIn.PATH
    )
    public ResponseEntity<BaseResponseDTO<List<InsurancePlanResponseDTO>>> getInsurancePlansByService(@PathVariable ServiceEnum service) {
        BaseResponseDTO<List<InsurancePlanResponseDTO>> response = new BaseResponseDTO<>();
        try {
            List<InsurancePlanResponseDTO> insurancePlans = insurancePlanRestService.getInsurancePlansByService(service);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Insurance plans fetched successfully");
            response.setTimestamp(new Date());
            response.setData(insurancePlans);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching insurance plans: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @GetMapping("/{id}")
    @Operation(
        summary = "Get insurance plan by ID",
        description = "Mengambil detail insurance plan berdasarkan ID. " +
                      "Hanya Superadmin, Customer, dan Insurance Provider yang dapat mengakses.",
        tags = {"Insurance Plans"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Insurance plan fetched successfully",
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
            description = "Insurance plan not found",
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
        description = "Insurance plan ID",
        example = "PLAN-001",
        required = true,
        in = ParameterIn.PATH
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> getInsurancePlansDetail(
            @PathVariable String id,
            Authentication authentication) {
        BaseResponseDTO<InsurancePlanResponseDTO> response = new BaseResponseDTO<>();
        
        // RBAC: Hanya Superadmin, Customer, dan Insurance Provider yang bisa lihat detail
        if (!hasSuperadminRole(authentication) && !hasCustomerRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin, customer, or insurance provider can view insurance plan details");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        try {
            InsurancePlanResponseDTO insurancePlanResponse = insurancePlanRestService.getInsuranceById(id);
            if(insurancePlanResponse == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Insurance plan not found");
                response.setTimestamp(new Date());
                response.setData(null);
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Insurance plan fetched successfully");
            response.setTimestamp(new Date());
            response.setData(insurancePlanResponse);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching insurance plan: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/create")
    @Operation(
        summary = "Create new insurance plan",
        description = "Membuat insurance plan baru. Hanya Superadmin dan Insurance Provider yang dapat membuat. " +
                      "Insurance Provider akan membuat plan dengan providerId dari user yang login.",
        tags = {"Insurance Plans"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Insurance plan created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Validation error or invalid values",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - User ID not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission to create plans",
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
        description = "Request body untuk membuat insurance plan",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = CreateInsurancePlanRequestDTO.class)
        )
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> createInsurancePlan(
            @Valid @RequestBody CreateInsurancePlanRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest request) {
        
        BaseResponseDTO<InsurancePlanResponseDTO> response = new BaseResponseDTO<>();
        
        // RBAC: Hanya Superadmin dan Insurance Provider yang bisa create
        if (!hasSuperadminRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin or insurance provider can create insurance plans");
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
        
        // Validasi: price, coverage, expiredByDays > 0
        if (requestDTO.getPrice() == null || requestDTO.getPrice() <= 0) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Price must be greater than 0");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        if (requestDTO.getCoverage() == null || requestDTO.getCoverage() <= 0) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Coverage must be greater than 0");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        if (requestDTO.getExpiredByDays() == null || requestDTO.getExpiredByDays() <= 0) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("ExpiredByDays must be greater than 0");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        
        try {
            // Ambil providerId dari userId yang login
            UUID userId = (UUID) request.getAttribute("userId");
            if (userId == null) {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setMessage("User ID not found in request context");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            String providerId = userId.toString();
            
            // Create insurance plan dengan providerId dari user yang login
            InsurancePlanResponseDTO insurancePlanResponse = insurancePlanRestService.createInsurancePlan(requestDTO, providerId);
            
            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("Insurance plan created successfully");
            response.setTimestamp(new Date());
            response.setData(insurancePlanResponse);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error creating insurance plan: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/update")
    @Operation(
        summary = "Update insurance plan",
        description = "Mengupdate insurance plan yang sudah ada. Hanya Superadmin dan Insurance Provider yang dapat mengupdate. " +
                      "Insurance Provider hanya dapat mengupdate plan miliknya sendiri.",
        tags = {"Insurance Plans"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Insurance plan updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Validation error or invalid values",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - User ID not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission or plan does not belong to provider",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Insurance plan not found",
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
        description = "Request body untuk update insurance plan",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = UpdateInsurancePlanRequestDTO.class)
        )
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> updateInsurancePlan(
            @Valid @RequestBody UpdateInsurancePlanRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest request) {
        
        BaseResponseDTO<InsurancePlanResponseDTO> response = new BaseResponseDTO<>();
        
        // RBAC: Hanya Superadmin dan Insurance Provider yang bisa update, Customer tidak bisa
        if (!hasSuperadminRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin or insurance provider can update insurance plans");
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
        
        // Validasi: price, coverage, expiredByDays > 0
        if (requestDTO.getPrice() == null || requestDTO.getPrice() <= 0) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Price must be greater than 0");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        if (requestDTO.getCoverage() == null || requestDTO.getCoverage() <= 0) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Coverage must be greater than 0");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        if (requestDTO.getExpiredByDays() == null || requestDTO.getExpiredByDays() <= 0) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("ExpiredByDays must be greater than 0");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        
        try {
            // Cek apakah insurance plan ada dan tidak deleted
            InsurancePlanResponseDTO existingPlan = insurancePlanRestService.getInsuranceById(requestDTO.getId());
            if (existingPlan == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Insurance plan not found or has been deleted");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            // Jika Insurance Provider (bukan Superadmin), validasi bahwa providerId sama dengan userId yang login
            if (hasInsuranceProviderRole(authentication) && !hasSuperadminRole(authentication)) {
                UUID userId = (UUID) request.getAttribute("userId");
                if (userId == null) {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setMessage("User ID not found in request context");
                    response.setTimestamp(new Date());
                    response.setData(null);
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
                }
                String providerId = userId.toString();
                
                // Validasi bahwa insurance plan yang akan diupdate adalah milik provider yang login
                if (!providerId.equals(existingPlan.getProviderId())) {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setMessage("Insurance provider can only update their own insurance plans");
                    response.setTimestamp(new Date());
                    response.setData(null);
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
                }
            }
            
            // Update insurance plan - ID diambil dari request body
            // providerId tidak bisa diubah karena tidak ada di DTO dan tidak di-update di service layer
            InsurancePlanResponseDTO insurancePlanResponse = insurancePlanRestService.updateInsurancePlan(requestDTO.getId(), requestDTO);
            
            if (insurancePlanResponse == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Insurance plan not found");
                response.setTimestamp(new Date());
                response.setData(null);
                
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Insurance plan updated successfully");
            response.setTimestamp(new Date());
            response.setData(insurancePlanResponse);
            
            return ResponseEntity.status(HttpStatus.OK).body(response);
            
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error updating insurance plan: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @DeleteMapping("/delete")
    @Operation(
        summary = "Delete insurance plan",
        description = "Menghapus insurance plan (soft delete). Hanya dapat dihapus jika semua OrderedPlan terkait sudah expired. " +
                      "Hanya Superadmin dan Insurance Provider yang dapat menghapus. Insurance Provider hanya dapat menghapus plan miliknya sendiri.",
        tags = {"Insurance Plans"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Insurance plan deleted successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad Request - Validation error or cannot delete plan with active ordered plans",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - User ID not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - User does not have permission or plan does not belong to provider",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BaseResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Insurance plan not found",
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
        description = "Request body untuk delete insurance plan",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = DeleteInsurancePlanRequestDTO.class)
        )
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<Boolean>> deleteInsurancePlan(
            @Valid @RequestBody DeleteInsurancePlanRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest request) {
        
        BaseResponseDTO<Boolean> response = new BaseResponseDTO<>();
        
        // RBAC: Hanya Superadmin dan Insurance Provider yang bisa delete, Customer tidak bisa
        if (!hasSuperadminRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin or insurance provider can delete insurance plans");
            response.setTimestamp(new Date());
            response.setData(false);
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
            response.setData(false);
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        
        try {
            // Cek apakah insurance plan ada dan tidak deleted
            InsurancePlanResponseDTO existingPlan = insurancePlanRestService.getInsuranceById(requestDTO.getId());
            if (existingPlan == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Insurance plan not found or has been deleted");
                response.setTimestamp(new Date());
                response.setData(false);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            // Jika Insurance Provider (bukan Superadmin), validasi bahwa providerId sama dengan userId yang login
            if (hasInsuranceProviderRole(authentication) && !hasSuperadminRole(authentication)) {
                UUID userId = (UUID) request.getAttribute("userId");
                if (userId == null) {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setMessage("User ID not found in request context");
                    response.setTimestamp(new Date());
                    response.setData(false);
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
                }
                String providerId = userId.toString();
                
                // Validasi bahwa insurance plan yang akan didelete adalah milik provider yang login
                if (!providerId.equals(existingPlan.getProviderId())) {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setMessage("Insurance provider can only delete their own insurance plans");
                    response.setTimestamp(new Date());
                    response.setData(false);
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
                }
            }
            
            // Delete insurance plan (soft delete)
            // Validasi bahwa semua OrderedPlan terkait sudah expired dilakukan di service layer
            boolean deleted = insurancePlanRestService.deleteInsurancePlan(requestDTO);
            
            if (!deleted) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Insurance plan not found");
                response.setTimestamp(new Date());
                response.setData(false);
                
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Insurance plan deleted successfully");
            response.setTimestamp(new Date());
            response.setData(true);
            
            return ResponseEntity.status(HttpStatus.OK).body(response);
            
            } catch (IllegalStateException e) {
            // Exception dari validasi OrderedPlan expired
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(false);
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error deleting insurance plan: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(false);
            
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
}

