package apap.ti._5.Insurance_2306203873_be.restdto.response.policy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simplified booking DTO used by insurance FE to populate vehicle rental booking dropdown.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRentalBookingSummaryDTO {
    private String id;        // booking ID (VR000001 format)
    private String code;      // vehicleId or vehicle info for display
    private String status;    // booking status (UPCOMING, ONGOING, DONE)
    private String statusName; // status name for display
}

