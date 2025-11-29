package apap.ti._5.Insurance_2306203873_be.restdto.request.bill;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateBillRequestDTO {
    private String customerID;
    private String serviceName;
    private String serviceReferenceId;
    private String description;
    private Long amount;
    private LocalDateTime dueDate;
}


