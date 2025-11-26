package apap.ti._5.Insurance_2306203873_be.restdto.request.topup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdatePaymentMethodStatusRequestDTO {

    @NotNull(message = "Payment method ID is required")
    private UUID paymentMethodId;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(?i)(ACTIVE|INACTIVE)$", message = "Status must be either ACTIVE or INACTIVE")
    private String status;
}

