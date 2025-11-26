package apap.ti._5.Insurance_2306203873_be.restdto.request.topup;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DeleteTopUpTransactionRequestDTO {

    @NotNull(message = "Top-up transaction ID is required")
    private UUID transactionId;
}

