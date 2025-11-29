package apap.ti._5.Insurance_2306203873_be.restdto.response.bill;

import lombok.Data;

@Data
public class BillResponseDTO {
    private String billID;
    private String customerID;
    private String serviceName;
    private String serviceReferenceId;
    private String description;
    private Long amount;
    private String status;
    private Integer statusCode;
}


