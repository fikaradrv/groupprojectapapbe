package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import java.util.List;

public interface PolicyRestService {
    PolicyResponseDTO createPolicy(CreatePolicyRequestDTO createPolicyRequestDTO, String userId);
    List<PolicyResponseDTO> getAllPolicies();
    List<PolicyResponseDTO> getAllPolicies(String userId, String role);
    List<PolicyResponseDTO> searchPoliciesById(String id);
    List<PolicyResponseDTO> searchPoliciesById(String id, String userId, String role);
    PolicyResponseDTO getPolicyById(String id, String userId, String role);
    PolicyResponseDTO payPolicy(PayPolicyRequestDTO payPolicyRequestDTO);
    long getPolicyCount();
    void updateExpiredStatus();
}

