package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306203873_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PolicyRestServiceImplTest {

    @Mock
    private PolicyRepository policyRepository;
    @Mock
    private InsurancePlanRepository insurancePlanRepository;
    @Mock
    private OrderedPlanRestService orderedPlanRestService;
    @Mock
    private OrderedPlanRepository orderedPlanRepository;
    @Mock
    private ClaimRepository claimRepository;

    @InjectMocks
    private PolicyRestServiceImpl service;

    @Test
    void createPolicy_generatesIdAndSaves() {
        when(policyRepository.count()).thenReturn(0L);
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull(any())).thenAnswer(inv -> {
            InsurancePlan plan = new InsurancePlan();
            plan.setId(inv.getArgument(0));
            plan.setApplicableService(List.of(ServiceEnum.FLIGHT));
            plan.setPrice(100000);
            plan.setCoverage(500000);
            return Optional.of(plan);
        });
        when(policyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRestService.createOrderedPlans(any(), any())).thenReturn(new ArrayList<>());
        
        CreatePolicyRequestDTO dto = new CreatePolicyRequestDTO();
        dto.setUserId("USER1");
        dto.setBookingId("BOOK1");
        dto.setService(ServiceEnum.FLIGHT);
        dto.setInsurancePlanIds(List.of("INS1"));

        PolicyResponseDTO result = service.createPolicy(dto);
        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void createPolicy_withDuplicateIds_throwsException() {
        CreatePolicyRequestDTO dto = new CreatePolicyRequestDTO();
        dto.setInsurancePlanIds(List.of("INS1", "INS1"));

        assertThrows(IllegalArgumentException.class, () -> service.createPolicy(dto));
    }

    @Test
    void getAllPolicies_returnsList() {
        Policy policy = new Policy();
        policy.setId("POL1");
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());

        List<PolicyResponseDTO> result = service.getAllPolicies();
        assertEquals(1, result.size());
    }

    @Test
    void searchPoliciesById_whenEmpty_returnsAll() {
        Policy policy = new Policy();
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());

        List<PolicyResponseDTO> result = service.searchPoliciesById("");
        assertEquals(1, result.size());
    }

    @Test
    void searchPoliciesById_whenNull_returnsAll() {
        Policy policy = new Policy();
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());

        List<PolicyResponseDTO> result = service.searchPoliciesById(null);
        assertEquals(1, result.size());
    }

    @Test
    void searchPoliciesById_whenTerm_callsRepositoryIgnoreCase() {
        Policy policy = new Policy();
        when(policyRepository.findByIdContainingIgnoreCase("POL")).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());

        List<PolicyResponseDTO> result = service.searchPoliciesById("POL");
        assertEquals(1, result.size());
    }

    @Test
    void updateExpiredStatus_updatesExpiredPlans() {
        OrderedPlan op = new OrderedPlan();
        op.setId("OP1");
        op.setExpiredDate(LocalDate.now().minusDays(1));
        op.setStatus("PAID");
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStatus("PAID");

        when(orderedPlanRepository.findAll()).thenReturn(List.of(op));
        when(claimRepository.existsByOrderedPlan_IdAndStatus(any(), any())).thenReturn(false);
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(List.of(op));

        service.updateExpiredStatus();
        verify(orderedPlanRepository, atLeastOnce()).save(any());
    }

    @Test
    void getPolicyById_whenFound_returnsDto() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setOrderedPlans(new ArrayList<>());
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));

        PolicyResponseDTO result = service.getPolicyById("POL1");
        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void getPolicyById_whenNotFound_returnsNull() {
        when(policyRepository.findById("POL999")).thenReturn(Optional.empty());

        PolicyResponseDTO result = service.getPolicyById("POL999");
        assertNull(result);
    }

    @Test
    void payPolicy_whenFound_updatesStatus() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setOrderedPlans(new ArrayList<>());
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(policyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PayPolicyRequestDTO dto = new PayPolicyRequestDTO();
        dto.setId("POL1");

        PolicyResponseDTO result = service.payPolicy(dto);
        assertNotNull(result);
        assertEquals("PAID", result.getStatus());
    }

    @Test
    void payPolicy_whenNotFound_returnsNull() {
        when(policyRepository.findById("POL999")).thenReturn(Optional.empty());

        PayPolicyRequestDTO dto = new PayPolicyRequestDTO();
        dto.setId("POL999");

        PolicyResponseDTO result = service.payPolicy(dto);
        assertNull(result);
    }

    @Test
    void getPolicyCount_returnsCount() {
        when(policyRepository.count()).thenReturn(5L);
        long result = service.getPolicyCount();
        assertEquals(5L, result);
    }
}
