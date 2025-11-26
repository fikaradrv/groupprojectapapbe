package apap.ti._5.Insurance_2306203873_be.restdto.response.topup;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class TopUpTransactionResponseDTO {
    private UUID id;
    private UUID endUserId;
    private Long amount;
    private UUID paymentMethodId;
    private String paymentMethodName;
    private String paymentMethodProvider;
    private LocalDateTime date;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}

