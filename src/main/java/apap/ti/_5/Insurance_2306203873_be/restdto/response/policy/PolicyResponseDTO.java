package apap.ti._5.Insurance_2306203873_be.restdto.response.policy;

import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Schema(description = "DTO response untuk policy insurance")
public class PolicyResponseDTO {
    
    @Schema(description = "ID policy", example = "POL-20250115-001")
    private String id;
    
    @Schema(description = "ID booking dari service terkait", example = "BOOK-20250115-001")
    private String bookingId;
    
    @Schema(description = "ID pengguna pemilik policy", example = "550e8400-e29b-41d4-a716-446655440000")
    private String userId;
    
    @Schema(description = "Tanggal mulai policy", example = "2025-01-15")
    private LocalDate startDate;
    
    @Schema(description = "Status policy (CREATED, PAID, EXPIRED)", example = "PAID")
    private String status;
    
    @Schema(description = "Jenis layanan yang di-insure", example = "FLIGHT")
    private ServiceEnum service;
    
    @Schema(description = "Total coverage dalam rupiah", example = "10000000")
    private Integer totalCoverage;
    
    @Schema(description = "Total harga policy dalam rupiah", example = "500000")
    private Integer totalPrice;
    
    @Schema(description = "Jumlah insurance plan yang digunakan", example = "2")
    private Integer planAmount;
    
    @Schema(description = "List ordered plans yang terkait dengan policy ini")
    private List<OrderedPlanResponseDTO> orderedPlans;
    
    @Schema(description = "Waktu pembuatan policy", example = "2025-01-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Waktu update terakhir", example = "2025-01-15T10:30:00")
    private LocalDateTime updatedAt;
}
