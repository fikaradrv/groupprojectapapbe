package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.restclient.BillServiceClient;
import apap.ti._5.Insurance_2306203873_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306203873_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PolicyRestServiceImpl implements PolicyRestService {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private InsurancePlanRepository insurancePlanRepository;

    @Autowired
    private OrderedPlanRestService orderedPlanRestService;

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private BillServiceClient billServiceClient;

    @Override
    @Transactional
    public PolicyResponseDTO createPolicy(CreatePolicyRequestDTO dto, String userId) {
        // Step 1: Validasi duplikat insurancePlanIds
        Set<String> uniqueIds = new HashSet<>(dto.getInsurancePlanIds());
        if (uniqueIds.size() != dto.getInsurancePlanIds().size()) {
            throw new IllegalArgumentException("Insurance Plan IDs cannot contain duplicates");
        }

        // Step 2: Validasi dan ambil InsurancePlan
        List<InsurancePlan> insurancePlans = new ArrayList<>();
        for (String insurancePlanId : dto.getInsurancePlanIds()) {
            InsurancePlan insurancePlan = insurancePlanRepository.findByIdAndDeletedAtIsNull(insurancePlanId)
                    .orElseThrow(() -> new IllegalArgumentException("Insurance Plan with ID " + insurancePlanId + " not found or deleted"));

            // Validasi applicableService sesuai dengan service dari Policy
            if (!insurancePlan.getApplicableService().contains(dto.getService())) {
                throw new IllegalArgumentException("Insurance Plan " + insurancePlanId + " is not applicable for service " + dto.getService());
            }

            insurancePlans.add(insurancePlan);
        }

        // Step 3: Generate Policy ID (UUID)
        String policyId = UUID.randomUUID().toString();

        // Step 4: Hitung total harga dan coverage
        Integer totalPrice = insurancePlans.stream()
                .mapToInt(InsurancePlan::getPrice)
                .sum();

        Integer totalCoverage = insurancePlans.stream()
                .mapToInt(InsurancePlan::getCoverage)
                .sum();

        // Step 5: Buat entity Policy dari DTO
        Policy policy = new Policy();
        policy.setId(policyId);
        policy.setUserId(userId);
        policy.setService(dto.getService());
        policy.setBookingId(dto.getBookingId());
        policy.setStartDate(LocalDate.now());
        policy.setStatus("CREATED");
        policy.setTotalPrice(totalPrice);
        policy.setTotalCoverage(totalCoverage);

        // Step 6: Simpan Policy terlebih dahulu (agar memiliki ID untuk OrderedPlan)
        policy = policyRepository.save(policy);

        // Step 7: Buat OrderedPlan untuk setiap InsurancePlan melalui OrderedPlanRestService
        List<OrderedPlan> orderedPlans = orderedPlanRestService.createOrderedPlans(policy, insurancePlans);

        // Step 8: Panggil Bill Service untuk membuat Bill terkait Policy ini
        try {
            billServiceClient.createBillForPolicy(policy);
        } catch (IllegalStateException ex) {
            // Throw exception supaya create policy dianggap gagal jika bill tidak dapat dibuat
            throw new IllegalArgumentException("Failed to create bill for policy: " + ex.getMessage(), ex);
        }

        // Step 9: Map entity ke Response DTO
        return mapToResponseDTO(policy, orderedPlans);
    }
    @Override
    public List<PolicyResponseDTO> getAllPolicies() {
        // Note: updateExpiredStatus() dipanggil di controller sebelum memanggil method ini
        // Jadi tidak perlu dipanggil lagi di sini
        
        List<Policy> policies = policyRepository.findAll();
        List<PolicyResponseDTO> policyResponseDTOs = new ArrayList<>();
        for (Policy policy : policies) {
            // Fetch orderedPlans untuk setiap policy
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
            policyResponseDTOs.add(mapToResponseDTO(policy, orderedPlans));
        }
        return policyResponseDTOs;
    }

    @Override
    public List<PolicyResponseDTO> getAllPolicies(String userId, String role) {
        List<Policy> policies;
        
        if ("SUPERADMIN".equals(role)) {
            // Superadmin bisa melihat semua policy
            policies = policyRepository.findAll();
        } else if ("CUSTOMER".equals(role)) {
            // Customer hanya bisa melihat policy yang dia buat
            policies = policyRepository.findByUserId(userId);
        } else if ("INSURANCE_PROVIDER".equals(role)) {
            // Insurance Provider bisa melihat policy yang menggunakan insurance plan yang terkait dengan dia
            // Ambil semua OrderedPlan yang memiliki InsurancePlan dengan providerId yang sama
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByInsurancePlan_ProviderId(userId);
            
            // Extract unique Policy dari OrderedPlan
            Set<String> policyIds = new HashSet<>();
            for (OrderedPlan orderedPlan : orderedPlans) {
                if (orderedPlan.getPolicy() != null) {
                    policyIds.add(orderedPlan.getPolicy().getId());
                }
            }
            
            // Fetch Policy berdasarkan IDs
            policies = new ArrayList<>();
            for (String policyId : policyIds) {
                policyRepository.findById(policyId).ifPresent(policies::add);
            }
        } else {
            // Role tidak dikenal, return empty list
            policies = new ArrayList<>();
        }
        
        List<PolicyResponseDTO> policyResponseDTOs = new ArrayList<>();
        for (Policy policy : policies) {
            // Fetch orderedPlans untuk setiap policy
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
            policyResponseDTOs.add(mapToResponseDTO(policy, orderedPlans));
        }
        return policyResponseDTOs;
    }

    @Override
    public List<PolicyResponseDTO> searchPoliciesById(String id) {
        List<Policy> policies;

        // If search term is empty or null, return all policies
        if (id == null || id.trim().isEmpty()) {
            policies = policyRepository.findAll();
        } else {
            // Search by id containing (case-insensitive)
            policies = policyRepository.findByIdContainingIgnoreCase(id.trim());
        }

        // Convert to DTOs
        List<PolicyResponseDTO> policyResponseDTOs = new ArrayList<>();
        for (Policy policy : policies) {
            // Fetch orderedPlans untuk setiap policy
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
            policyResponseDTOs.add(mapToResponseDTO(policy, orderedPlans));
        }
        return policyResponseDTOs;
    }

    @Override
    public List<PolicyResponseDTO> searchPoliciesById(String id, String userId, String role) {
        List<Policy> allFilteredPolicies;
        
        // First, get policies based on role (same logic as getAllPolicies)
        if ("SUPERADMIN".equals(role)) {
            allFilteredPolicies = policyRepository.findAll();
        } else if ("CUSTOMER".equals(role)) {
            allFilteredPolicies = policyRepository.findByUserId(userId);
        } else if ("INSURANCE_PROVIDER".equals(role)) {
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByInsurancePlan_ProviderId(userId);
            Set<String> policyIds = new HashSet<>();
            for (OrderedPlan orderedPlan : orderedPlans) {
                if (orderedPlan.getPolicy() != null) {
                    policyIds.add(orderedPlan.getPolicy().getId());
                }
            }
            allFilteredPolicies = new ArrayList<>();
            for (String policyId : policyIds) {
                policyRepository.findById(policyId).ifPresent(allFilteredPolicies::add);
            }
        } else {
            allFilteredPolicies = new ArrayList<>();
        }
        
        // Then filter by search term if provided
        List<Policy> policies;
        if (id == null || id.trim().isEmpty()) {
            policies = allFilteredPolicies;
        } else {
            String searchTerm = id.trim().toLowerCase();
            policies = allFilteredPolicies.stream()
                    .filter(policy -> policy.getId().toLowerCase().contains(searchTerm))
                    .collect(Collectors.toList());
        }

        // Convert to DTOs
        List<PolicyResponseDTO> policyResponseDTOs = new ArrayList<>();
        for (Policy policy : policies) {
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
            policyResponseDTOs.add(mapToResponseDTO(policy, orderedPlans));
        }
        return policyResponseDTOs;
    }

    /**
     * Method untuk update status EXPIRED untuk semua OrderedPlan dan Policy
     * Dipanggil setiap kali halaman PolicyView diakses
     */
    @Override
    public void updateExpiredStatus() {
        LocalDate today = LocalDate.now();
        
        // Step 1: Update status OrderedPlan yang expired
        List<OrderedPlan> allOrderedPlans = orderedPlanRepository.findAll();
        for (OrderedPlan orderedPlan : allOrderedPlans) {
            // Skip jika status sudah ACCEPTED atau CLAIMED (tidak bisa expired jika sudah di-claim)
            if ("ACCEPTED".equals(orderedPlan.getStatus()) || "CLAIMED".equals(orderedPlan.getStatus())) {
                continue;
            }
            
            // Cek apakah ada Claim dengan status ACCEPTED untuk OrderedPlan ini
            boolean hasAcceptedClaim = claimRepository.existsByOrderedPlan_IdAndStatus(
                    orderedPlan.getId(), 
                    "ACCEPTED"
            );
            
            // Jika expiredDate sudah lewat dan tidak ada Claim ACCEPTED, update status menjadi EXPIRED
            if (orderedPlan.getExpiredDate().isBefore(today) && !hasAcceptedClaim) {
                orderedPlan.setStatus("EXPIRED");
                orderedPlanRepository.save(orderedPlan);
            }
        }
        
        // Step 2: Update status Policy yang expired
        List<Policy> allPolicies = policyRepository.findAll();
        for (Policy policy : allPolicies) {
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
            
            // Skip jika Policy sudah FULLY_CLAIMED atau PARTIALLY_CLAIMED
            if ("FULLY_CLAIMED".equals(policy.getStatus()) || "PARTIALLY_CLAIMED".equals(policy.getStatus())) {
                continue;
            }
            
            // Cek apakah semua OrderedPlan tidak ada yang berstatus CLAIMED dan sudah expired
            boolean allOrderedPlansExpired = true;
            boolean hasAnyAcceptedClaim = false;
            
            for (OrderedPlan orderedPlan : orderedPlans) {
                // Cek apakah ada Claim ACCEPTED untuk OrderedPlan ini
                boolean hasAcceptedClaim = claimRepository.existsByOrderedPlan_IdAndStatus(
                        orderedPlan.getId(), 
                        "ACCEPTED"
                );
                
                if (hasAcceptedClaim) {
                    hasAnyAcceptedClaim = true;
                    allOrderedPlansExpired = false;
                    break;
                }
                
                // Cek apakah OrderedPlan sudah expired atau tidak
                if (!"EXPIRED".equals(orderedPlan.getStatus()) && 
                    !orderedPlan.getExpiredDate().isBefore(today)) {
                    // Jika ada yang belum expired, Policy tidak bisa expired
                    allOrderedPlansExpired = false;
                    break;
                }
            }
            
            // Jika semua OrderedPlan sudah expired dan tidak ada Claim ACCEPTED, update Policy status menjadi EXPIRED
            if (allOrderedPlansExpired && !hasAnyAcceptedClaim && orderedPlans.size() > 0) {
                policy.setStatus("EXPIRED");
                policyRepository.save(policy);
            }
        }
    }

    @Override
    public PolicyResponseDTO getPolicyById(String id, String userId, String role) {
        Policy policy = policyRepository.findById(id).orElse(null);
        if (policy == null) {
            return null;
        }

        // RBAC check: verify user has access to this policy
        if ("SUPERADMIN".equals(role)) {
            // Superadmin can access all policies
        } else if ("CUSTOMER".equals(role)) {
            // Customer can only access policies they created
            if (!policy.getUserId().equals(userId)) {
                return null; // Access denied
            }
        } else if ("INSURANCE_PROVIDER".equals(role)) {
            // Insurance Provider can only access policies that use their insurance plans
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
            boolean hasAccess = false;
            for (OrderedPlan orderedPlan : orderedPlans) {
                if (orderedPlan.getInsurancePlan() != null && 
                    orderedPlan.getInsurancePlan().getProviderId().equals(userId)) {
                    hasAccess = true;
                    break;
                }
            }
            if (!hasAccess) {
                return null; // Access denied
            }
        } else {
            // Unknown role, deny access
            return null;
        }

        // User has access, return policy
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findByPolicyId(policy.getId());
        return mapToResponseDTO(policy, orderedPlans);
    }

    @Override
    public PolicyResponseDTO payPolicy(PayPolicyRequestDTO payPolicyRequestDTO) {
        // Endpoint payPolicy sekarang hanya memeriksa dan menampilkan status policy
        // setelah proses pembayaran dilakukan melalui Billing Service.
        // Tidak lagi mengubah status menjadi PAID secara langsung.

        // Cari Policy berdasarkan ID
        Policy policy = policyRepository.findById(payPolicyRequestDTO.getId()).orElse(null);
        if (policy == null) {
            return null;
        }

        // Acceptance criteria: Tidak dapat dipanggil untuk Policy yang berstatus Expired
        if ("EXPIRED".equalsIgnoreCase(policy.getStatus())) {
            throw new IllegalArgumentException("Cannot pay policy with status EXPIRED");
        }

        // Hanya kembalikan status terkini (CREATED / PAID / dll) ke caller.
        // Status PAID akan di-set oleh callback dari Billing Service.
        List<OrderedPlan> orderedPlans = policy.getOrderedPlans() != null
                ? policy.getOrderedPlans()
                : new ArrayList<>();
        return mapToResponseDTO(policy, orderedPlans);
    }
    @Override
    public long getPolicyCount() {
        return policyRepository.count();
    }

    private PolicyResponseDTO mapToResponseDTO(Policy policy, List<OrderedPlan> orderedPlans) {
        // Map OrderedPlans ke OrderedPlanResponseDTO
        List<OrderedPlanResponseDTO> orderedPlanDTOs = new ArrayList<>();
        for (OrderedPlan orderedPlan : orderedPlans) {
            orderedPlanDTOs.add(orderedPlanRestService.mapToResponseDTO(orderedPlan));
        }

        return PolicyResponseDTO.builder()
                .id(policy.getId())
                .userId(policy.getUserId())
                .bookingId(policy.getBookingId())
                .service(policy.getService())
                .startDate(policy.getStartDate())
                .status(policy.getStatus())
                .totalPrice(policy.getTotalPrice())
                .totalCoverage(policy.getTotalCoverage())
                .planAmount(orderedPlans.size())
                .orderedPlans(orderedPlanDTOs)
                .createdAt(policy.getCreatedAt())
                .updatedAt(policy.getUpdatedAt())
                .build();
    }
}

