package apap.ti._5.Insurance_2306203873_be.restcontroller.topup;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreateTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeleteTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdateTopUpStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.TopUpTransactionResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.topup.TopUpTransactionRestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/topups")
public class TopUpTransactionRestController {

    private final TopUpTransactionRestService topUpTransactionRestService;

    public TopUpTransactionRestController(TopUpTransactionRestService topUpTransactionRestService) {
        this.topUpTransactionRestService = topUpTransactionRestService;
    }

    @DeleteMapping("/delete")
    public ResponseEntity<BaseResponseDTO<TopUpTransactionResponseDTO>> deleteTopUpTransaction(
            @Valid @RequestBody DeleteTopUpTransactionRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication
    ) {
        BaseResponseDTO<TopUpTransactionResponseDTO> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin can delete top-up transactions");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Validation failed: " + errors);
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            TopUpTransactionResponseDTO deleted = topUpTransactionRestService.deleteTopUpTransaction(requestDTO);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Top-up transaction deleted successfully");
            response.setTimestamp(new Date());
            response.setData(deleted);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (ResponseStatusException e) {
            response.setStatus(e.getStatusCode().value());
            response.setMessage(e.getReason());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(e.getStatusCode()).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error deleting top-up transaction: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<BaseResponseDTO<List<TopUpTransactionResponseDTO>>> getAllTopUpTransactions(
            Authentication authentication,
            @RequestParam(required = false) String status
    ) {
        BaseResponseDTO<List<TopUpTransactionResponseDTO>> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin can view all top-up transactions");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            List<TopUpTransactionResponseDTO> data = topUpTransactionRestService.getAllTopUpTransactions(status);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("All top-up transactions fetched successfully");
            response.setTimestamp(new Date());
            response.setData(data);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching top-up transactions: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/my")
    public ResponseEntity<BaseResponseDTO<List<TopUpTransactionResponseDTO>>> getCustomerTopUpTransactions(
            Authentication authentication,
            HttpServletRequest httpServletRequest,
            @RequestParam(required = false) String status
    ) {
        BaseResponseDTO<List<TopUpTransactionResponseDTO>> response = new BaseResponseDTO<>();

        if (!hasCustomerRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer can view their top-up transactions");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        UUID userId = (UUID) httpServletRequest.getAttribute("userId");
        if (userId == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setMessage("User context not found");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        try {
            List<TopUpTransactionResponseDTO> data = topUpTransactionRestService.getTopUpTransactionsByCustomer(userId, status);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Customer top-up transactions fetched successfully");
            response.setTimestamp(new Date());
            response.setData(data);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching customer top-up transactions: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<TopUpTransactionResponseDTO>> getTopUpTransactionById(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        BaseResponseDTO<TopUpTransactionResponseDTO> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin can view top-up transactions");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            TopUpTransactionResponseDTO data = topUpTransactionRestService.getTopUpTransactionById(id);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Top-up transaction fetched successfully");
            response.setTimestamp(new Date());
            response.setData(data);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (ResponseStatusException e) {
            response.setStatus(e.getStatusCode().value());
            response.setMessage(e.getReason());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(e.getStatusCode()).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching top-up transaction: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/update-status")
    public ResponseEntity<BaseResponseDTO<TopUpTransactionResponseDTO>> updateTopUpStatus(
            @Valid @RequestBody UpdateTopUpStatusRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        BaseResponseDTO<TopUpTransactionResponseDTO> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin can update top-up status");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Validation failed: " + errors);
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            TopUpTransactionResponseDTO updated = topUpTransactionRestService.updateTopUpStatus(requestDTO, authorizationHeader);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Top-up transaction status updated successfully");
            response.setTimestamp(new Date());
            response.setData(updated);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (ResponseStatusException e) {
            response.setStatus(e.getStatusCode().value());
            response.setMessage(e.getReason());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(e.getStatusCode()).body(response);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error updating top-up status: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<TopUpTransactionResponseDTO>> createTopUpTransaction(
            @Valid @RequestBody CreateTopUpTransactionRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication,
            HttpServletRequest httpServletRequest
    ) {
        BaseResponseDTO<TopUpTransactionResponseDTO> response = new BaseResponseDTO<>();

        if (!hasCustomerRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only customer is allowed to create top-up transactions");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        UUID userId = (UUID) httpServletRequest.getAttribute("userId");
        if (userId == null || !userId.equals(requestDTO.getEndUserId())) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("End user ID does not match authenticated user");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage("Validation failed: " + errors);
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            TopUpTransactionResponseDTO created = topUpTransactionRestService.createTopUpTransaction(requestDTO);
            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("Top-up transaction created successfully");
            response.setTimestamp(new Date());
            response.setData(created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error creating top-up transaction: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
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
}

