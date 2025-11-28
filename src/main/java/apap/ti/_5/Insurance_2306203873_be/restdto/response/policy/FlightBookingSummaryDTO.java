package apap.ti._5.Insurance_2306203873_be.restdto.response.policy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simplified booking DTO used by insurance FE to populate booking dropdown.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightBookingSummaryDTO {
    private String id;
    private String code;
    private Integer status;
}


