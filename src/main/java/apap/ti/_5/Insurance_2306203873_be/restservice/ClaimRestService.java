package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.Claim;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.CreateClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.ProcessClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import java.util.List;

public interface ClaimRestService {
    ClaimResponseDTO createClaim(CreateClaimRequestDTO createClaimRequestDTO, String userId, String role);
    ClaimResponseDTO processClaim(ProcessClaimRequestDTO processClaimRequestDTO, String userId, String role);
    List<ClaimResponseDTO> getAllClaims(String status, String insurancePlanId, String userId, String role);
    ClaimResponseDTO getClaimById(String id);
    ClaimResponseDTO mapClaimToResponseDTO(Claim claim);
    long getClaimCount();

}

