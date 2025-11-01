package apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan;

import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreateInsurancePlanRequestDTO {
    
    @NotBlank(message = "Provider ID cannot be empty")
    private String providerId;

    @NotBlank(message = "Plan Name cannot be empty")
    private String planName;

    @NotNull(message = "Price cannot be null")
    @Min(value = 0, message = "Price must be a non-negative value")
    private Integer price;

    @NotNull(message = "Coverage cannot be null")
    @Min(value = 0, message = "Coverage must be a non-negative value")
    private Integer coverage;

    @NotBlank(message = "Coverage Details cannot be empty")
    private String coverageDetails;

    @NotNull(message = "Expired By Days cannot be null")
    @Min(value = 1, message = "Expired By Days must be at least 1")
    private Integer expiredByDays;

    @NotEmpty(message = "Applicable Services cannot be empty")
    private List<ServiceEnum> applicableService;
}
