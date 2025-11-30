package apap.ti._5.Insurance_2306203873_be.restdto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "Base response wrapper for all API responses")
public class BaseResponseDTO <T> {
    
    @Schema(description = "HTTP status code", example = "200")
    private int status;
    
    @Schema(description = "Response message", example = "Success")
    private String message;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, timezone = "Asia/Jakarta")
    @Schema(description = "Response timestamp", example = "2025-01-15T10:30:00+07:00")
    private Date timestamp;
    
    @Schema(description = "Response data payload (varies by endpoint)")
    private T data;
    
}
