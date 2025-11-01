package apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class DeleteInsurancePlanRequestDTO {
    @NotNull(message = "Insurance Plan ID is required")
    private String id;
}

