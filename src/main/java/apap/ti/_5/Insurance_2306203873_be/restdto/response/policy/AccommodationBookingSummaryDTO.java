package apap.ti._5.Insurance_2306203873_be.restdto.response.policy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simplified booking DTO used by insurance FE to populate accommodation booking dropdown.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccommodationBookingSummaryDTO {
    private String id;        // bookingID
    private String code;      // propertyName + roomName (or roomTypeName) for display
    private Integer status;   // booking status (0, 1, 2, etc.)
    private String statusName; // status name for display
}

