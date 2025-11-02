package apap.ti._5.Insurance_2306203873_be.restdto.response.claim;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ClaimResponseDTO {
    private String id;
    private String orderedPlanId;
    private String insurancePlanId;
    private String insurancePlanName;
    private String status;
    private String proof;
    private String rejectionReason;
    private String rejectionDescription;
    private LocalDateTime rejectionTimestamp;
    private String acceptedNote;
    private LocalDateTime acceptedTimestamp;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

