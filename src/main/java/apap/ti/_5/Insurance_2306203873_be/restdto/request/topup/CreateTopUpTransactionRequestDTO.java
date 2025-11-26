package apap.ti._5.Insurance_2306203873_be.restdto.request.topup;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateTopUpTransactionRequestDTO {

    @NotNull(message = "End user ID is required")
    private UUID endUserId;

    @NotNull(message = "Payment method ID is required")
    private UUID paymentMethodId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Long amount;
}

