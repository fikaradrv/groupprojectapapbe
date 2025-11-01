package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.CreateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.UpdateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.DeleteInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.insuranceplan.InsurancePlanResponseDTO;
import java.util.List;

public interface InsurancePlanRestService {
    InsurancePlanResponseDTO createInsurancePlan(CreateInsurancePlanRequestDTO createInsurancePlanRequestDTO);
    List<InsurancePlanResponseDTO> getAllInsurancePlans();
    InsurancePlanResponseDTO getInsuranceById(String id);
    InsurancePlanResponseDTO updateInsurancePlan(String id, UpdateInsurancePlanRequestDTO updateInsurancePlanRequestDTO);
    boolean deleteInsurancePlan(DeleteInsurancePlanRequestDTO deleteInsurancePlanRequestDTO);
    long getInsurancePlanCount();
}
