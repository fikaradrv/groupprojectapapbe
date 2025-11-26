package apap.ti._5.Insurance_2306203873_be.restdto.response.auth;

import lombok.Data;
import java.util.UUID;

@Data
public class ValidateTokenResponseDTO {
    private String token;
    private UUID id;
    private String username;
    private String email;
    private String name;
    private String roleName;
}

