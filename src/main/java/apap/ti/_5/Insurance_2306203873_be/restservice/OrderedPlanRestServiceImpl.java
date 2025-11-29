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
import java.util.UUID;

@Service
public class OrderedPlanRestServiceImpl implements OrderedPlanRestService {

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;

    @Autowired
    private ClaimRestService claimRestService;

    @Override
    @Transactional
    public List<OrderedPlan> createOrderedPlans(Policy policy, List<InsurancePlan> insurancePlans) {
        List<OrderedPlan> orderedPlans = new ArrayList<>();

        for (InsurancePlan insurancePlan : insurancePlans) {
            // Generate OrderedPlan ID menggunakan UUID
            String orderedPlanId = UUID.randomUUID().toString();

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
    public OrderedPlanResponseDTO getOrderedPlanById(String id, String userId, String role) {
        OrderedPlan orderedPlan = orderedPlanRepository.findById(id).orElse(null);
        if (orderedPlan == null) {
            return null;
        }

        // RBAC check: verify user has access to this OrderedPlan
        if ("SUPERADMIN".equals(role)) {
            // Superadmin can access all OrderedPlans
        } else if ("CUSTOMER".equals(role)) {
            // Customer can only access OrderedPlans with Policy that belongs to them
            if (orderedPlan.getPolicy() == null || !orderedPlan.getPolicy().getUserId().equals(userId)) {
                return null; // Access denied
            }
        } else {
            // Unknown role or other roles, deny access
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

