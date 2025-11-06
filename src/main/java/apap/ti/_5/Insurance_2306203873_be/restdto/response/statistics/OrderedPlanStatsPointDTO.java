package apap.ti._5.Insurance_2306203873_be.restdto.response.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderedPlanStatsPointDTO {
    private String label; // e.g., "Aug" or "2025-08"
    private int year;
    private int month; // 1-12
    private long count;
}


