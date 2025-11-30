package apap.ti._5.Insurance_2306203873_be.restdto.request.claim;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "DTO untuk membuat claim baru")
public class CreateClaimRequestDTO {
    
    @NotBlank(message = "Ordered Plan ID cannot be empty")
    @Schema(description = "ID ordered plan yang akan di-claim", example = "ORD-20250115-001", required = true)
    private String orderedPlanId;
    
    @NotBlank(message = "Proof cannot be empty")
    @Schema(description = "Bukti claim (URL atau base64 encoded image)", example = "https://example.com/proof.jpg", required = true)
    private String proof;
}
