package apap.ti._5.Insurance_2306203873_be.restdto.request.policy;

import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "DTO untuk membuat policy insurance baru")
public class CreatePolicyRequestDTO {
    
    @NotNull(message = "Service cannot be null")
    @Schema(description = "Jenis layanan yang di-insure (FLIGHT, ACCOMMODATION, RENTALS, TOUR_PACKAGE)", 
            example = "FLIGHT", required = true)
    private ServiceEnum service;
    
    @NotBlank(message = "Booking ID cannot be empty")
    @Schema(description = "ID booking dari service terkait", example = "BOOK-20250115-001", required = true)
    private String bookingId;
    
    @NotEmpty(message = "Insurance Plan IDs cannot be empty")
    @Schema(description = "List ID insurance plan yang akan digunakan", 
            example = "[\"PLAN-001\", \"PLAN-002\"]", required = true)
    private List<String> insurancePlanIds;
}
