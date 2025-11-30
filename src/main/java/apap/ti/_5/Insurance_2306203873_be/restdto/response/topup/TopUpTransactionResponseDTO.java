package apap.ti._5.Insurance_2306203873_be.restdto.response.topup;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "DTO response untuk transaksi top up")
public class TopUpTransactionResponseDTO {
    
    @Schema(description = "ID transaksi top up", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;
    
    @Schema(description = "ID pengguna yang melakukan top up", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID endUserId;
    
    @Schema(description = "Jumlah top up dalam rupiah", example = "50000")
    private Long amount;
    
    @Schema(description = "ID metode pembayaran yang digunakan", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID paymentMethodId;
    
    @Schema(description = "Nama metode pembayaran", example = "Bank Transfer")
    private String paymentMethodName;
    
    @Schema(description = "Provider metode pembayaran", example = "BCA")
    private String paymentMethodProvider;
    
    @Schema(description = "Tanggal transaksi", example = "2025-01-15T10:30:00")
    private LocalDateTime date;
    
    @Schema(description = "Status transaksi (PENDING, SUCCESS, FAILED)", example = "SUCCESS")
    private String status;
    
    @Schema(description = "Waktu pembuatan transaksi", example = "2025-01-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Waktu update terakhir", example = "2025-01-15T10:30:00")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Waktu penghapusan (soft delete)", example = "2025-01-15T10:30:00")
    private LocalDateTime deletedAt;
}

