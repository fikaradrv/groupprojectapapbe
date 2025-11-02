package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.Claim;
import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.ClaimRestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderedPlanRestServiceImpl implements OrderedPlanRestService {

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;

    @Autowired
    private ClaimRestService claimRestService;

    @Override
    @Transactional
    public List<OrderedPlan> createOrderedPlans(Policy policy, List<InsurancePlan> insurancePlans) {
        // Generate base sequence dari count OrderedPlan untuk Policy ini (mirip InsurancePlan yang pakai count())
        String policyId = policy.getId();
        long baseCount = orderedPlanRepository.countByPolicyId(policyId);
        
        List<OrderedPlan> orderedPlans = new ArrayList<>();

        for (int i = 0; i < insurancePlans.size(); i++) {
            InsurancePlan insurancePlan = insurancePlans.get(i);
            
            // Generate OrderedPlan ID: {Policy_ID}-OP{sequence}
            // Sequence dimulai dari baseCount + 1 + i (untuk multiple OrderedPlan dalam batch yang sama)
            // Mirip InsurancePlan: count() + 1
            long sequence = baseCount + 1 + i;
            String orderedPlanId = policyId + "-OP" + sequence;

            // Hitung expiredDate: startDate + expiredByDays dari InsurancePlan
            LocalDate expiredDate = policy.getStartDate().plusDays(insurancePlan.getExpiredByDays());

            // Buat entity OrderedPlan dari InsurancePlan
            OrderedPlan orderedPlan = new OrderedPlan();
            orderedPlan.setId(orderedPlanId);
            orderedPlan.setStatus("ORDERED");
            orderedPlan.setExpiredDate(expiredDate);
            orderedPlan.setPolicy(policy);
            orderedPlan.setInsurancePlan(insurancePlan);

            orderedPlans.add(orderedPlan);
        }

        // Simpan semua OrderedPlan
        return orderedPlanRepository.saveAll(orderedPlans);
    }

    @Override
    public OrderedPlanResponseDTO getOrderedPlanById(String id) {
        OrderedPlan orderedPlan = orderedPlanRepository.findById(id).orElse(null);
        if (orderedPlan == null) {
            return null;
        }
        return mapToResponseDTO(orderedPlan);
    }

    @Override
    public OrderedPlanResponseDTO mapToResponseDTO(OrderedPlan orderedPlan) {
        // Hitung claimsCount dari relasi claims
        Integer claimsCount = orderedPlan.getClaims() != null ? orderedPlan.getClaims().size() : 0;

        // Map Claims ke ClaimResponseDTO list (bisa null/empty jika belum ada claim)
        List<ClaimResponseDTO> claimDTOs = new ArrayList<>();
        if (orderedPlan.getClaims() != null && !orderedPlan.getClaims().isEmpty()) {
            for (Claim claim : orderedPlan.getClaims()) {
                claimDTOs.add(claimRestService.mapClaimToResponseDTO(claim));
            }
        }

        return OrderedPlanResponseDTO.builder()
                .id(orderedPlan.getId())
                .insurancePlanId(orderedPlan.getInsurancePlan().getId())
                .status(orderedPlan.getStatus())
                .expiredDate(orderedPlan.getExpiredDate())
                .claimsCount(claimsCount)
                .claims(claimDTOs)
                .createdAt(orderedPlan.getCreatedAt())
                .updatedAt(orderedPlan.getUpdatedAt())
                .build();
    }
}

