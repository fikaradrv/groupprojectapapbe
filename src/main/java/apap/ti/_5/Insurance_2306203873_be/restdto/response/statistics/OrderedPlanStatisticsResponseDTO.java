package apap.ti._5.Insurance_2306203873_be.restdto.response.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderedPlanStatisticsResponseDTO {
    private int periodMonths; // 3, 6, 12
    private String service;   // ALL, FLIGHT, ACCOMMODATION, TOUR_PACKAGE, RENTALS
    private List<OrderedPlanStatsPointDTO> points;
}


