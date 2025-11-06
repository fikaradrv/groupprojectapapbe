package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.Claim;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.CreateClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.ProcessClaimRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClaimRestServiceImpl implements ClaimRestService {

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;

    @Autowired
    private PolicyRepository policyRepository;

    @Override
    public ClaimResponseDTO createClaim(CreateClaimRequestDTO createClaimRequestDTO) {
        // Step 1: Validasi dan ambil OrderedPlan
        OrderedPlan orderedPlan = orderedPlanRepository.findById(createClaimRequestDTO.getOrderedPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Ordered Plan with ID " + createClaimRequestDTO.getOrderedPlanId() + " not found"));

        // Step 2: Validasi apakah OrderedPlan sudah expired
        LocalDate today = LocalDate.now();
        if (orderedPlan.getExpiredDate().isBefore(today)) {
            // Cek apakah ada Claim dengan status ACCEPTED (jika ada, tidak bisa expired)
            boolean hasAcceptedClaim = claimRepository.existsByOrderedPlan_IdAndStatus(
                    createClaimRequestDTO.getOrderedPlanId(), 
                    "ACCEPTED"
            );
            if (!hasAcceptedClaim && !"ACCEPTED".equals(orderedPlan.getStatus())) {
                // Update status OrderedPlan menjadi EXPIRED
                orderedPlan.setStatus("EXPIRED");
                orderedPlanRepository.save(orderedPlan);
                throw new IllegalArgumentException("Cannot create new claim: Ordered Plan has expired. The expired date (" + orderedPlan.getExpiredDate() + ") has passed.");
            }
        }

        // Step 3: Validasi apakah OrderedPlan status sudah EXPIRED
        if ("EXPIRED".equals(orderedPlan.getStatus())) {
            throw new IllegalArgumentException("Cannot create new claim: Ordered Plan has expired.");
        }

        // Step 4: Validasi apakah masih ada claim yang aktif (status WAITING_FOR_REVIEW)
        boolean hasActiveClaim = claimRepository.existsByOrderedPlan_IdAndStatus(
                createClaimRequestDTO.getOrderedPlanId(), 
                "WAITING_FOR_REVIEW"
        );
        if (hasActiveClaim) {
            throw new IllegalArgumentException("Cannot create new claim: There is still an active claim (WAITING_FOR_REVIEW) for this Ordered Plan. Please wait until the current claim is processed (accepted or rejected).");
        }

        // Step 5: Validasi status OrderedPlan harus PAID sebelum bisa klaim
        if (!"PAID".equalsIgnoreCase(orderedPlan.getStatus())) {
            throw new IllegalArgumentException("Cannot create new claim: Ordered Plan must be in PAID status to create a claim. Current status: " + orderedPlan.getStatus());
        }

        // Step 6: Count claims per orderedPlanId
        long count = claimRepository.countByOrderedPlan_Id(createClaimRequestDTO.getOrderedPlanId());

        // Step 7: Generate Claim ID dengan format: {orderedPlanId}-CLAIM{count+1}
        String claimId = createClaimRequestDTO.getOrderedPlanId() + "-CLAIM" + (count + 1);

        // Step 8: Buat entity Claim dari DTO
        Claim claim = Claim.builder()
                .id(claimId)
                .orderedPlan(orderedPlan)
                .proof(createClaimRequestDTO.getProof())
                .status("WAITING_FOR_REVIEW")
                .build();

        // Step 9: Save entity
        claim = claimRepository.save(claim);

        // Step 10: Update status OrderedPlan menjadi "WAITING_FOR_REVIEW"
        orderedPlan.setStatus("WAITING_FOR_REVIEW");
        orderedPlanRepository.save(orderedPlan);

        // Step 11: Map entity ke Response DTO
        return mapClaimToResponseDTO(claim);
    }

    @Override
    public ClaimResponseDTO processClaim(ProcessClaimRequestDTO processClaimRequestDTO) {
        // Step 1: Validasi dan ambil Claim
        Claim claim = claimRepository.findById(processClaimRequestDTO.getClaimId())
                .orElseThrow(() -> new IllegalArgumentException("Claim with ID " + processClaimRequestDTO.getClaimId() + " not found"));

        // Step 2: Validasi claim status harus WAITING_FOR_REVIEW
        if (!"WAITING_FOR_REVIEW".equals(claim.getStatus())) {
            throw new IllegalArgumentException("Claim can only be processed if status is WAITING_FOR_REVIEW. Current status: " + claim.getStatus());
        }

        // Step 3: Validasi decision dan field yang required
        String decision = processClaimRequestDTO.getDecision().toUpperCase();
        if (!"ACCEPT".equals(decision) && !"REJECT".equals(decision)) {
            throw new IllegalArgumentException("Decision must be either ACCEPT or REJECT");
        }

        // Step 4: Validasi conditional fields
        if ("ACCEPT".equals(decision)) {
            if (processClaimRequestDTO.getAcceptanceNote() == null || processClaimRequestDTO.getAcceptanceNote().trim().isEmpty()) {
                throw new IllegalArgumentException("Acceptance Note is required when decision is ACCEPT");
            }
        } else if ("REJECT".equals(decision)) {
            if (processClaimRequestDTO.getRejectionReason() == null || processClaimRequestDTO.getRejectionReason().trim().isEmpty()) {
                throw new IllegalArgumentException("Rejection Reason is required when decision is REJECT");
            }
            if (processClaimRequestDTO.getRejectionDescription() == null || processClaimRequestDTO.getRejectionDescription().trim().isEmpty()) {
                throw new IllegalArgumentException("Rejection Description is required when decision is REJECT");
            }
        }

        // Step 5: Update Claim berdasarkan decision
        OrderedPlan orderedPlan = claim.getOrderedPlan();
        if ("ACCEPT".equals(decision)) {
            // Update Claim untuk ACCEPT
            claim.setStatus("ACCEPTED");
            claim.setAcceptedNote(processClaimRequestDTO.getAcceptanceNote());
            claim.setAcceptedTimestamp(LocalDateTime.now());
            claim = claimRepository.save(claim);

            // Update OrderedPlan status menjadi CLAIMED
            orderedPlan.setStatus("CLAIMED");
            orderedPlanRepository.save(orderedPlan);

            // Update Policy status
            Policy policy = orderedPlan.getPolicy();
            updatePolicyStatusForAccept(policy);
            policyRepository.save(policy);

        } else if ("REJECT".equals(decision)) {
            // Update Claim untuk REJECT
            claim.setStatus("REJECTED");
            claim.setRejectionReason(processClaimRequestDTO.getRejectionReason());
            claim.setRejectionDescription(processClaimRequestDTO.getRejectionDescription());
            claim.setRejectionTimestamp(LocalDateTime.now());
            claim = claimRepository.save(claim);

            // Update OrderedPlan status
            long rejectedCount = claimRepository.countByOrderedPlan_IdAndStatus(orderedPlan.getId(), "REJECTED");
            if (rejectedCount >= 3) {
                // Jika sudah ada 3 claims dengan status REJECTED, OrderedPlan status menjadi REJECTED
                orderedPlan.setStatus("REJECTED");
                orderedPlanRepository.save(orderedPlan);
            } else {
                // Jika belum 3 rejected, kembalikan status OrderedPlan ke PAID agar bisa di-claim lagi
                orderedPlan.setStatus("PAID");
                orderedPlanRepository.save(orderedPlan);
            }
        }

        // Step 6: Map entity ke Response DTO
        return mapClaimToResponseDTO(claim);
    }

    // Helper method untuk update Policy status saat claim ACCEPTED
    private void updatePolicyStatusForAccept(Policy policy) {
        // Fetch semua OrderedPlan untuk Policy ini
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());

        // Cek apakah ada OrderedPlan dengan status CLAIMED (ada Claim ACCEPTED)
        long claimedCount = orderedPlans.stream()
                .filter(op -> "CLAIMED".equals(op.getStatus()))
                .count();

        // Cek total OrderedPlan
        long totalOrderedPlans = orderedPlans.size();

        // Update Policy status berdasarkan business rules
        if (claimedCount == totalOrderedPlans && totalOrderedPlans > 0) {
            // Semua OrderedPlan sudah CLAIMED
            policy.setStatus("FULLY_CLAIMED");
        } else if (claimedCount > 0) {
            // Minimal 1 OrderedPlan sudah CLAIMED
            policy.setStatus("PARTIALLY_CLAIMED");
        }
        // Jika belum ada yang CLAIMED, Policy status tidak diupdate (tetap PAID atau CREATED)
    }

    @Override
    public ClaimResponseDTO getClaimById(String id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Claim with ID " + id + " not found"));
        return mapClaimToResponseDTO(claim);
    }

    @Override
    public List<ClaimResponseDTO> getAllClaims(String status, String insurancePlanId) {
        List<Claim> claims;
        
        // Filter berdasarkan status dan insurancePlanId jika keduanya ada
        if (status != null && !status.isEmpty() && insurancePlanId != null && !insurancePlanId.isEmpty()) {
            claims = claimRepository.findByStatusAndOrderedPlan_InsurancePlan_Id(status, insurancePlanId);
        }
        // Filter berdasarkan status saja
        else if (status != null && !status.isEmpty()) {
            claims = claimRepository.findByStatus(status);
        }
        // Filter berdasarkan insurancePlanId saja
        else if (insurancePlanId != null && !insurancePlanId.isEmpty()) {
            claims = claimRepository.findByOrderedPlan_InsurancePlan_Id(insurancePlanId);
        }
        // Tidak ada filter, return semua
        else {
            claims = claimRepository.findAll();
        }
        
        return claims.stream()
                .map(this::mapClaimToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ClaimResponseDTO mapClaimToResponseDTO(Claim claim) {
        OrderedPlan orderedPlan = claim.getOrderedPlan();
        String insurancePlanId = orderedPlan.getInsurancePlan().getId();
        String insurancePlanName = orderedPlan.getInsurancePlan().getPlanName();
        
        return ClaimResponseDTO.builder()
                .id(claim.getId())
                .orderedPlanId(claim.getOrderedPlan().getId())
                .insurancePlanId(insurancePlanId)
                .insurancePlanName(insurancePlanName)
                .status(claim.getStatus())
                .proof(claim.getProof())
                .rejectionReason(claim.getRejectionReason())
                .rejectionDescription(claim.getRejectionDescription())
                .rejectionTimestamp(claim.getRejectionTimestamp())
                .acceptedNote(claim.getAcceptedNote())
                .acceptedTimestamp(claim.getAcceptedTimestamp())
                .createdAt(claim.getCreatedAt())
                .updatedAt(claim.getUpdatedAt())
                .build();
    }

    @Override
    public long getClaimCount() {
        return claimRepository.count();
    }
}

