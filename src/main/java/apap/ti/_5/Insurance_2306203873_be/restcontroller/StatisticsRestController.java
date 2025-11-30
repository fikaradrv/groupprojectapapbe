package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.statistics.OrderedPlanStatisticsResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.StatisticsRestService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/api/statistics")
@Tag(name = "Statistics", description = "Statistics endpoints")
public class StatisticsRestController {

    @Autowired
    private StatisticsRestService statisticsRestService;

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

    @GetMapping("/ordered-plans")
    @Operation(
        summary = "Get ordered plan statistics",
        description = "Mengambil statistik ordered plan berdasarkan periode (bulan) dan service. " +
                      "Hanya Superadmin dan Insurance Provider yang dapat mengakses. " +
                      "Insurance Provider hanya melihat statistik untuk plans miliknya sendiri.",
        tags = {"Statistics"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Statistics fetched successfully",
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
        name = "months",
        description = "Period in months (default: 3)",
        example = "6",
        required = false,
        in = ParameterIn.QUERY
    )
    @Parameter(
        name = "service",
        description = "Service filter (ALL, FLIGHT, ACCOMMODATION, RENTALS, TOUR_PACKAGE) - default: ALL",
        example = "FLIGHT",
        required = false,
        in = ParameterIn.QUERY
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BaseResponseDTO<OrderedPlanStatisticsResponseDTO>> getOrderedPlanStats(
            @RequestParam(name = "months", defaultValue = "3") int months,
            @RequestParam(name = "service", defaultValue = "ALL") String service,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {
        
        BaseResponseDTO<OrderedPlanStatisticsResponseDTO> response = new BaseResponseDTO<>();
        
        // RBAC: hanya Superadmin dan Insurance Provider yang boleh mengakses
        if (!hasSuperadminRole(authentication) && !hasInsuranceProviderRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin or insurance provider can view statistics");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        try {
            // Extract userId dan role dari request
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            String userId = userIdFromToken != null ? userIdFromToken.toString() : null;
            String role = getRoleFromAuthentication(authentication);
            
            OrderedPlanStatisticsResponseDTO statistics = statisticsRestService.getOrderedPlanStatistics(months, service, userId, role);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Statistics fetched successfully");
            response.setTimestamp(new Date());
            response.setData(statistics);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching statistics: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}


