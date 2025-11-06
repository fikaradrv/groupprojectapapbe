package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.CreateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.UpdateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.DeleteInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.insuranceplan.InsurancePlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.InsurancePlanRestService;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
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
@RequestMapping("/api/insuranceplans")
public class InsurancePlanRestController {
    @Autowired
    private InsurancePlanRestService insurancePlanRestService;

    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<InsurancePlanResponseDTO>>> getAllInsurancePlans(
            @RequestParam(required = false) String search) {
        BaseResponseDTO<List<InsurancePlanResponseDTO>> response = new BaseResponseDTO<>();
        try {
            List<InsurancePlanResponseDTO> insurancePlans;
            if (search != null) {
                insurancePlans = insurancePlanRestService.searchInsurancePlansById(search);
            } else {
                insurancePlans = insurancePlanRestService.getAllInsurancePlans();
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
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> getInsurancePlansDetail(@PathVariable String id) {
        BaseResponseDTO<InsurancePlanResponseDTO> response = new BaseResponseDTO<>();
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
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> createInsurancePlan(
            @Valid @RequestBody CreateInsurancePlanRequestDTO requestDTO,
            BindingResult bindingResult) {
        
        BaseResponseDTO<InsurancePlanResponseDTO> response = new BaseResponseDTO<>();
        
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
            // Create insurance plan
            InsurancePlanResponseDTO insurancePlanResponse = insurancePlanRestService.createInsurancePlan(requestDTO);
            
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
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> updateInsurancePlan(
            @Valid @RequestBody UpdateInsurancePlanRequestDTO requestDTO,
            BindingResult bindingResult) {
        
        BaseResponseDTO<InsurancePlanResponseDTO> response = new BaseResponseDTO<>();
        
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
            // Update insurance plan - ID diambil dari request body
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
    public ResponseEntity<BaseResponseDTO<Boolean>> deleteInsurancePlan(
            @Valid @RequestBody DeleteInsurancePlanRequestDTO requestDTO,
            BindingResult bindingResult) {
        
        BaseResponseDTO<Boolean> response = new BaseResponseDTO<>();
        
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
            // Delete insurance plan (soft delete)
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
            
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Error deleting insurance plan: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(false);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

