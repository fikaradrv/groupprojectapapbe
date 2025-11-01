package apap.ti._5.Insurance_2306203873_be.restdto.request.policy;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PayPolicyRequestDTO {

    @NotNull(message = "Policy ID cannot be null")
    private String id;
}
