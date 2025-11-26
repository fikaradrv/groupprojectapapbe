package apap.ti._5.Insurance_2306203873_be.restdto.request.topup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateTopUpStatusRequestDTO {

    @NotNull(message = "Top-up transaction ID is required")
    private UUID transactionId;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(?i)(SUCCESS|FAILED)$", message = "Status must be SUCCESS or FAILED")
    private String status;
}

