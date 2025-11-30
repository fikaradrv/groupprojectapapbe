package apap.ti._5.Insurance_2306203873_be.restdto.request.topup;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "DTO untuk membuat transaksi top up")
public class CreateTopUpTransactionRequestDTO {

    @NotNull(message = "End user ID is required")
    @Schema(description = "ID pengguna yang melakukan top up", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
    private UUID endUserId;

    @NotNull(message = "Payment method ID is required")
    @Schema(description = "ID metode pembayaran yang digunakan", example = "550e8400-e29b-41d4-a716-446655440001", required = true)
    private UUID paymentMethodId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    @Schema(description = "Jumlah top up dalam rupiah", example = "50000", required = true)
    private Long amount;
}

