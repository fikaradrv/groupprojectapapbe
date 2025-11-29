package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.OrderedPlanRestService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/api/orderedplans")
public class OrderedPlanRestController {
    @Autowired
    private OrderedPlanRestService orderedPlanRestService;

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

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<OrderedPlanResponseDTO>> getOrderedPlanById(
            @PathVariable String id,
            Authentication authentication,
            HttpServletRequest httpServletRequest) {
        BaseResponseDTO<OrderedPlanResponseDTO> response = new BaseResponseDTO<>();
        
        // RBAC: hanya Customer dan Superadmin yang boleh mengakses
        if (!hasCustomerRole(authentication) && !hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer or superadmin can view ordered plan details");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        try {
            // Extract userId dan role dari request
            UUID userIdFromToken = (UUID) httpServletRequest.getAttribute("userId");
            String userId = userIdFromToken != null ? userIdFromToken.toString() : null;
            String role = getRoleFromAuthentication(authentication);
            
            OrderedPlanResponseDTO orderedPlanResponse = orderedPlanRestService.getOrderedPlanById(id, userId, role);
            if (orderedPlanResponse == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Ordered plan not found or you don't have access to this ordered plan");
                response.setTimestamp(new Date());
                response.setData(null);
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Ordered plan fetched successfully");
            response.setTimestamp(new Date());
            response.setData(orderedPlanResponse);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching ordered plan: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
