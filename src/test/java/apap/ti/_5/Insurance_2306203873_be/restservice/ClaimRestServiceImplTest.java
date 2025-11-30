package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.Claim;
import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.CreateClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.ProcessClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClaimRestServiceImplTest {

    @Mock
    private ClaimRepository claimRepository;
    @Mock
    private OrderedPlanRepository orderedPlanRepository;
    @Mock
    private PolicyRepository policyRepository;

    @InjectMocks
    private ClaimRestServiceImpl service;

    @Test
    void createClaim_whenNotPaid_throws() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("ORDERED");
        op.setExpiredDate(LocalDate.now().plusDays(5));
        Policy policy = new Policy();
        policy.setUserId("USER1");
        op.setPolicy(policy);
        when(orderedPlanRepository.findById("POL1-OP1")).thenReturn(Optional.of(op));

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("p");

        assertThrows(IllegalArgumentException.class, () -> service.createClaim(req, "USER1", "CUSTOMER"));
    }

    @Test
    void createClaim_whenPaid_createsSuccessfully() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        op.setExpiredDate(LocalDate.now().plusDays(5));
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setUserId("USER1");
        op.setPolicy(policy);
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        op.setInsurancePlan(plan);
        when(orderedPlanRepository.findById("POL1-OP1")).thenReturn(Optional.of(op));
        when(claimRepository.existsByOrderedPlan_IdAndStatus(any(), any())).thenReturn(false);
        when(claimRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        ClaimResponseDTO result = service.createClaim(req, "USER1", "CUSTOMER");
        assertNotNull(result);
        assertNotNull(result.getId());
    }

    @Test
    void createClaim_whenExpired_throws() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("EXPIRED");
        op.setExpiredDate(LocalDate.now().minusDays(5));
        Policy policy = new Policy();
        policy.setUserId("USER1");
        op.setPolicy(policy);
        when(orderedPlanRepository.findById("POL1-OP1")).thenReturn(Optional.of(op));
        when(claimRepository.existsByOrderedPlan_IdAndStatus(any(), any())).thenReturn(false);

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("p");

        assertThrows(IllegalArgumentException.class, () -> service.createClaim(req, "USER1", "CUSTOMER"));
    }

    @Test
    void createClaim_whenActiveClaimExists_throws() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        op.setExpiredDate(LocalDate.now().plusDays(5));
        Policy policy = new Policy();
        policy.setUserId("USER1");
        op.setPolicy(policy);
        when(orderedPlanRepository.findById("POL1-OP1")).thenReturn(Optional.of(op));
        when(claimRepository.existsByOrderedPlan_IdAndStatus("POL1-OP1", "WAITING_FOR_REVIEW")).thenReturn(true);

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("p");

        assertThrows(IllegalArgumentException.class, () -> service.createClaim(req, "USER1", "CUSTOMER"));
    }

    @Test
    void processClaim_whenAccept_updatesStatus() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStatus("PAID");
        op.setPolicy(policy);
        claim.setOrderedPlan(op);
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        plan.setProviderId("PROVIDER1");
        op.setInsurancePlan(plan);

        when(claimRepository.findById("POL1-OP1-CLAIM1")).thenReturn(Optional.of(claim));
        when(claimRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(List.of(op));
        when(policyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        ClaimResponseDTO result = service.processClaim(req, "PROVIDER1", "INSURANCE_PROVIDER");
        assertNotNull(result);
        assertEquals("ACCEPTED", result.getStatus());
    }

    @Test
    void processClaim_whenReject_lessThan3_updatesToPaid() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        op.setPolicy(new Policy());
        claim.setOrderedPlan(op);
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        plan.setProviderId("PROVIDER1");
        op.setInsurancePlan(plan);

        when(claimRepository.findById("POL1-OP1-CLAIM1")).thenReturn(Optional.of(claim));
        when(claimRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(claimRepository.countByOrderedPlan_IdAndStatus(any(), any())).thenReturn(1L);
        when(orderedPlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("REJECT");
        req.setRejectionReason("Reason");
        req.setRejectionDescription("Desc");

        ClaimResponseDTO result = service.processClaim(req, "PROVIDER1", "INSURANCE_PROVIDER");
        assertNotNull(result);
        assertEquals("REJECTED", result.getStatus());
    }

    @Test
    void processClaim_whenReject_3Times_updatesToRejected() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        op.setPolicy(new Policy());
        claim.setOrderedPlan(op);
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        plan.setProviderId("PROVIDER1");
        op.setInsurancePlan(plan);

        when(claimRepository.findById("POL1-OP1-CLAIM1")).thenReturn(Optional.of(claim));
        when(claimRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(claimRepository.countByOrderedPlan_IdAndStatus(any(), any())).thenReturn(3L);
        when(orderedPlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("REJECT");
        req.setRejectionReason("Reason");
        req.setRejectionDescription("Desc");

        ClaimResponseDTO result = service.processClaim(req, "PROVIDER1", "INSURANCE_PROVIDER");
        assertNotNull(result);
        assertEquals("REJECTED", result.getStatus());
    }

    @Test
    void getAllClaims_withNoFilters_returnsAll() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        op.setInsurancePlan(plan);
        claim.setOrderedPlan(op);
        when(claimRepository.findAll()).thenReturn(List.of(claim));

        List<ClaimResponseDTO> result = service.getAllClaims(null, null, null, "SUPERADMIN");
        assertEquals(1, result.size());
    }

    @Test
    void getAllClaims_withStatusFilter_returnsFiltered() {
        Claim claim = new Claim();
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        op.setInsurancePlan(plan);
        claim.setOrderedPlan(op);
        when(claimRepository.findAll()).thenReturn(List.of(claim));

        List<ClaimResponseDTO> result = service.getAllClaims("WAITING_FOR_REVIEW", null, null, "SUPERADMIN");
        assertEquals(1, result.size());
    }

    @Test
    void getAllClaims_withInsuranceProviderRole_returnsFiltered() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        plan.setProviderId("PROVIDER1");
        op.setInsurancePlan(plan);
        claim.setOrderedPlan(op);
        op.setClaims(List.of(claim));
        when(orderedPlanRepository.findByInsurancePlan_ProviderId("PROVIDER1")).thenReturn(List.of(op));

        List<ClaimResponseDTO> result = service.getAllClaims(null, null, "PROVIDER1", "INSURANCE_PROVIDER");
        assertEquals(1, result.size());
    }

    @Test
    void createClaim_withSuperadminRole_createsSuccessfully() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        op.setExpiredDate(LocalDate.now().plusDays(5));
        Policy policy = new Policy();
        policy.setUserId("USER1");
        op.setPolicy(policy);
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        op.setInsurancePlan(plan);
        when(orderedPlanRepository.findById("POL1-OP1")).thenReturn(Optional.of(op));
        when(claimRepository.existsByOrderedPlan_IdAndStatus(any(), any())).thenReturn(false);
        when(claimRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        ClaimResponseDTO result = service.createClaim(req, null, "SUPERADMIN");
        assertNotNull(result);
    }

    @Test
    void createClaim_withCustomerRole_deniesAccessForOtherUserPolicy() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        op.setExpiredDate(LocalDate.now().plusDays(5));
        Policy policy = new Policy();
        policy.setUserId("USER2");
        op.setPolicy(policy);
        when(orderedPlanRepository.findById("POL1-OP1")).thenReturn(Optional.of(op));

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        assertThrows(IllegalArgumentException.class, () -> service.createClaim(req, "USER1", "CUSTOMER"));
    }

    @Test
    void processClaim_withSuperadminRole_processesSuccessfully() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStatus("PAID");
        op.setPolicy(policy);
        claim.setOrderedPlan(op);
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        op.setInsurancePlan(plan);

        when(claimRepository.findById("POL1-OP1-CLAIM1")).thenReturn(Optional.of(claim));
        when(claimRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(List.of(op));
        when(policyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        ClaimResponseDTO result = service.processClaim(req, null, "SUPERADMIN");
        assertNotNull(result);
        assertEquals("ACCEPTED", result.getStatus());
    }

    @Test
    void processClaim_withInsuranceProviderRole_deniesAccessForOtherProvider() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        claim.setStatus("WAITING_FOR_REVIEW");
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        op.setStatus("PAID");
        claim.setOrderedPlan(op);
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setProviderId("PROVIDER2");
        op.setInsurancePlan(plan);

        when(claimRepository.findById("POL1-OP1-CLAIM1")).thenReturn(Optional.of(claim));

        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        assertThrows(IllegalArgumentException.class, () -> service.processClaim(req, "PROVIDER1", "INSURANCE_PROVIDER"));
    }

    @Test
    void getClaimById_whenFound_returnsDto() {
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        OrderedPlan op = new OrderedPlan();
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        plan.setPlanName("Plan 1");
        op.setInsurancePlan(plan);
        claim.setOrderedPlan(op);
        when(claimRepository.findById("POL1-OP1-CLAIM1")).thenReturn(Optional.of(claim));

        ClaimResponseDTO result = service.getClaimById("POL1-OP1-CLAIM1");
        assertNotNull(result);
        assertEquals("POL1-OP1-CLAIM1", result.getId());
    }

    @Test
    void getClaimCount_returnsCount() {
        when(claimRepository.count()).thenReturn(10L);
        long result = service.getClaimCount();
        assertEquals(10L, result);
    }
}
