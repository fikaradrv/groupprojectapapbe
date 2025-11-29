package apap.ti._5.Insurance_2306203873_be.restdto.request.payment;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentCallbackRequestDTO {

    @NotBlank(message = "serviceReferenceId is required")
    private String serviceReferenceId; // will hold policyId

    @NotBlank(message = "status is required")
    private String status; // expected "PAID"
}


