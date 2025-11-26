package apap.ti._5.Insurance_2306203873_be.restcontroller.topup;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreatePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.PaymentMethodResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdatePaymentMethodStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeletePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.topup.PaymentMethodRestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/payment-methods")
public class PaymentMethodRestController {

    private final PaymentMethodRestService paymentMethodRestService;

    public PaymentMethodRestController(PaymentMethodRestService paymentMethodRestService) {
        this.paymentMethodRestService = paymentMethodRestService;
    }

    @GetMapping("/active-list")
    public ResponseEntity<BaseResponseDTO<List<PaymentMethodResponseDTO>>> getActivePaymentMethodsForCustomer(
            Authentication authentication
    ) {
        BaseResponseDTO<List<PaymentMethodResponseDTO>> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication) && !hasCustomerRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin or customer is allowed to view active payment methods");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            List<PaymentMethodResponseDTO> methods = paymentMethodRestService.getAllPaymentMethods("ACTIVE");
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Active payment methods fetched successfully");
            response.setTimestamp(new Date());
            response.setData(methods);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching active payment methods: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<BaseResponseDTO<List<PaymentMethodResponseDTO>>> getAllPaymentMethods(
            Authentication authentication,
            @RequestParam(required = false) String status
    ) {
        BaseResponseDTO<List<PaymentMethodResponseDTO>> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin is allowed to view payment methods");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            List<PaymentMethodResponseDTO> methods = paymentMethodRestService.getAllPaymentMethods(status);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Payment methods fetched successfully");
            response.setTimestamp(new Date());
            response.setData(methods);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error fetching payment methods: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<BaseResponseDTO<PaymentMethodResponseDTO>> deletePaymentMethod(
            @Valid @RequestBody DeletePaymentMethodRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication
    ) {
        BaseResponseDTO<PaymentMethodResponseDTO> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin is allowed to delete payment methods");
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
            PaymentMethodResponseDTO deleted = paymentMethodRestService.deletePaymentMethod(requestDTO);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Payment method deleted successfully");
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
            response.setMessage("Error deleting payment method: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/update-status")
    public ResponseEntity<BaseResponseDTO<PaymentMethodResponseDTO>> updatePaymentMethodStatus(
            @Valid @RequestBody UpdatePaymentMethodStatusRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication
    ) {
        BaseResponseDTO<PaymentMethodResponseDTO> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin is allowed to update payment method status");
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
            PaymentMethodResponseDTO updated = paymentMethodRestService.updatePaymentMethodStatus(requestDTO);
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Payment method status updated successfully");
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
            response.setMessage("Error updating payment method status: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<PaymentMethodResponseDTO>> createPaymentMethod(
            @Valid @RequestBody CreatePaymentMethodRequestDTO requestDTO,
            BindingResult bindingResult,
            Authentication authentication
    ) {

        BaseResponseDTO<PaymentMethodResponseDTO> response = new BaseResponseDTO<>();

        if (!hasSuperadminRole(authentication)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setMessage("Only superadmin is allowed to create payment methods");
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
            PaymentMethodResponseDTO created = paymentMethodRestService.createPaymentMethod(requestDTO);
            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("Payment method created successfully");
            response.setTimestamp(new Date());
            response.setData(created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpStatus.CONFLICT.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error creating payment method: " + e.getMessage());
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
}

