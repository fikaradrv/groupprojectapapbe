package apap.ti._5.Insurance_2306203873_be.restdto.response.claim;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Schema(description = "DTO response untuk claim")
public class ClaimResponseDTO {
    
    @Schema(description = "ID claim", example = "CLM-20250115-001")
    private String id;
    
    @Schema(description = "ID ordered plan yang di-claim", example = "ORD-20250115-001")
    private String orderedPlanId;
    
    @Schema(description = "ID insurance plan", example = "PLAN-001")
    private String insurancePlanId;
    
    @Schema(description = "Nama insurance plan", example = "Basic Flight Insurance")
    private String insurancePlanName;
    
    @Schema(description = "Status claim (PENDING, ACCEPTED, REJECTED)", example = "PENDING")
    private String status;
    
    @Schema(description = "Bukti claim (URL atau base64 encoded image)", example = "https://example.com/proof.jpg")
    private String proof;
    
    @Schema(description = "Alasan penolakan (jika rejected)", example = "Invalid proof")
    private String rejectionReason;
    
    @Schema(description = "Deskripsi penolakan (jika rejected)", example = "Proof image is not clear")
    private String rejectionDescription;
    
    @Schema(description = "Waktu penolakan", example = "2025-01-15T10:30:00")
    private LocalDateTime rejectionTimestamp;
    
    @Schema(description = "Catatan penerimaan (jika accepted)", example = "Claim approved")
    private String acceptedNote;
    
    @Schema(description = "Waktu penerimaan", example = "2025-01-15T10:30:00")
    private LocalDateTime acceptedTimestamp;
    
    @Schema(description = "Waktu pembuatan claim", example = "2025-01-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Waktu update terakhir", example = "2025-01-15T10:30:00")
    private LocalDateTime updatedAt;
}

