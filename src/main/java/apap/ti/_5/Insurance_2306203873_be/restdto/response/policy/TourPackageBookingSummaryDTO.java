package apap.ti._5.Insurance_2306203873_be.restdto.response.policy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simplified booking DTO used by insurance FE to populate tour package booking dropdown.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourPackageBookingSummaryDTO {
    private String id;        // package ID (PKG-20241130-001 format)
    private String code;      // packageName for display
    private String status;    // package status (Pending, Processed, Paid, etc.)
    private String statusName; // status name for display
}

