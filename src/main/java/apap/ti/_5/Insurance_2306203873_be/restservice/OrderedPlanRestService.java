package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;

import java.util.List;
public interface OrderedPlanRestService {
    List<OrderedPlan> createOrderedPlans(Policy policy, List<InsurancePlan> insurancePlans);
    OrderedPlanResponseDTO mapToResponseDTO(OrderedPlan orderedPlan);
    OrderedPlanResponseDTO getOrderedPlanById(String id, String userId, String role);
}

