package apap.ti._5.Insurance_2306203873_be.restdto.request.topup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreatePaymentMethodRequestDTO {

    @NotBlank(message = "Method name is required")
    @Size(max = 100, message = "Method name must be at most 100 characters")
    private String methodName;

    @NotBlank(message = "Provider is required")
    @Size(max = 100, message = "Provider must be at most 100 characters")
    private String provider;
}

