package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.CreateClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.ProcessClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.ClaimRestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimRestController {

    @Autowired
    private ClaimRestService claimRestService;

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> createClaim(
            @Valid @RequestBody CreateClaimRequestDTO requestDTO,
            BindingResult bindingResult) {

        BaseResponseDTO<ClaimResponseDTO> response = new BaseResponseDTO<>();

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
            // Create claim
            ClaimResponseDTO claimResponse = claimRestService.createClaim(requestDTO);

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
    public ResponseEntity<BaseResponseDTO<List<ClaimResponseDTO>>> getAllClaims(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String insurancePlanId) {
        BaseResponseDTO<List<ClaimResponseDTO>> response = new BaseResponseDTO<>();
        try {
            List<ClaimResponseDTO> claims = claimRestService.getAllClaims(status, insurancePlanId);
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
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> processClaim(
            @Valid @RequestBody ProcessClaimRequestDTO requestDTO,
            BindingResult bindingResult) {

        BaseResponseDTO<ClaimResponseDTO> response = new BaseResponseDTO<>();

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
            // Process claim
            ClaimResponseDTO claimResponse = claimRestService.processClaim(requestDTO);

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
