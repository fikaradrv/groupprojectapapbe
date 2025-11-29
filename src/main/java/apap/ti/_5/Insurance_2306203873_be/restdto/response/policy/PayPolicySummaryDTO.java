package apap.ti._5.Insurance_2306203873_be.restdto.response.policy;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PayPolicySummaryDTO {
    private String policyId;
    private Integer totalPrice;

    // Bill-related info
    private String billId;
    private String billStatus;
}


