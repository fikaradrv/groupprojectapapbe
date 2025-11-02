package apap.ti._5.Insurance_2306203873_be.restdto.request.claim;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProcessClaimRequestDTO {
    
    @NotBlank(message = "Claim ID cannot be empty")
    private String claimId;
    
    @NotBlank(message = "Decision cannot be empty")
    private String decision; 
    
   
    private String acceptanceNote;
    
    
    private String rejectionReason;
    
    
    private String rejectionDescription;
}

