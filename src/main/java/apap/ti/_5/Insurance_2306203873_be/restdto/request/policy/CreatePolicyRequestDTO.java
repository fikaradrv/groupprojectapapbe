package apap.ti._5.Insurance_2306203873_be.restdto.request.policy;

import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreatePolicyRequestDTO {
    
    @NotBlank(message = "User ID cannot be empty")
    private String userId;
    
    @NotNull(message = "Service cannot be null")
    private ServiceEnum service;
    
    @NotBlank(message = "Booking ID cannot be empty")
    private String bookingId;
    
    @NotEmpty(message = "Insurance Plan IDs cannot be empty")
    private List<String> insurancePlanIds;
}
