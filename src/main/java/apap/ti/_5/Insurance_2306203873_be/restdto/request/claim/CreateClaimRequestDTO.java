package apap.ti._5.Insurance_2306203873_be.restdto.request.claim;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreateClaimRequestDTO {
    
    @NotBlank(message = "Ordered Plan ID cannot be empty")
    private String orderedPlanId;
    
    @NotBlank(message = "Proof cannot be empty")
    private String proof;
}
