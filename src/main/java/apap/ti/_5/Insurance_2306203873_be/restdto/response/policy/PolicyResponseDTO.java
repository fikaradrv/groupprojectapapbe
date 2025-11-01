package apap.ti._5.Insurance_2306203873_be.restdto.response.policy;

import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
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
public class PolicyResponseDTO {
    private String id;
    private String bookingId;
    private String userId;
    private LocalDate startDate;
    private String status;
    private ServiceEnum service;
    private Integer totalCoverage;
    private Integer totalPrice;
    private Integer planAmount;
    private List<OrderedPlanResponseDTO> orderedPlans;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
