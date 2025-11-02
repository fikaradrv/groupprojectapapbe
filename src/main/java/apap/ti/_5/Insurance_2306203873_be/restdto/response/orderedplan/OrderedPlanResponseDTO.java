package apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan;

import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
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
public class OrderedPlanResponseDTO {
    private String id;
    private String insurancePlanId;
    private String status;
    private LocalDate expiredDate;
    private Integer claimsCount;
    private List<ClaimResponseDTO> claims;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
