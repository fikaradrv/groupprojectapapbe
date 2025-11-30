package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306203873_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306203873_be.restclient.BillServiceClient;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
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
    @Mock
    private BillServiceClient billServiceClient;

    @InjectMocks
    private PolicyRestServiceImpl service;

    @Test
    void createPolicy_generatesIdAndSaves() {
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
        when(billServiceClient.createBillForPolicy(any())).thenReturn(null);
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);
        
        CreatePolicyRequestDTO dto = new CreatePolicyRequestDTO();
        dto.setBookingId("BOOK1");
        dto.setService(ServiceEnum.FLIGHT);
        dto.setInsurancePlanIds(List.of("INS1"));

        PolicyResponseDTO result = service.createPolicy(dto, "USER1");
        assertNotNull(result);
        assertNotNull(result.getId());
    }

    @Test
    void createPolicy_withDuplicateIds_throwsException() {
        CreatePolicyRequestDTO dto = new CreatePolicyRequestDTO();
        dto.setInsurancePlanIds(List.of("INS1", "INS1"));

        assertThrows(IllegalArgumentException.class, () -> service.createPolicy(dto, "USER1"));
    }

    @Test
    void createPolicy_withInvalidInsurancePlan_throwsException() {
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS1")).thenReturn(Optional.empty());
        
        CreatePolicyRequestDTO dto = new CreatePolicyRequestDTO();
        dto.setBookingId("BOOK1");
        dto.setService(ServiceEnum.FLIGHT);
        dto.setInsurancePlanIds(List.of("INS1"));

        assertThrows(IllegalArgumentException.class, () -> service.createPolicy(dto, "USER1"));
    }

    @Test
    void createPolicy_withIncompatibleService_throwsException() {
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull(any())).thenAnswer(inv -> {
            InsurancePlan plan = new InsurancePlan();
            plan.setId(inv.getArgument(0));
            plan.setApplicableService(List.of(ServiceEnum.ACCOMMODATION));
            plan.setPrice(100000);
            plan.setCoverage(500000);
            return Optional.of(plan);
        });
        
        CreatePolicyRequestDTO dto = new CreatePolicyRequestDTO();
        dto.setBookingId("BOOK1");
        dto.setService(ServiceEnum.FLIGHT);
        dto.setInsurancePlanIds(List.of("INS1"));

        assertThrows(IllegalArgumentException.class, () -> service.createPolicy(dto, "USER1"));
    }

    @Test
    void createPolicy_whenBillCreationFails_throwsException() {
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
        when(billServiceClient.createBillForPolicy(any())).thenThrow(new IllegalStateException("Bill service error"));
        
        CreatePolicyRequestDTO dto = new CreatePolicyRequestDTO();
        dto.setBookingId("BOOK1");
        dto.setService(ServiceEnum.FLIGHT);
        dto.setInsurancePlanIds(List.of("INS1"));

        assertThrows(IllegalArgumentException.class, () -> service.createPolicy(dto, "USER1"));
    }

    @Test
    void getAllPolicies_returnsList() {
        Policy policy = new Policy();
        policy.setId("POL1");
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.getAllPolicies(null, "SUPERADMIN");
        assertEquals(1, result.size());
    }

    @Test
    void getAllPolicies_withSuperadminRole_returnsAllPolicies() {
        Policy policy1 = new Policy();
        policy1.setId("POL1");
        Policy policy2 = new Policy();
        policy2.setId("POL2");
        when(policyRepository.findAll()).thenReturn(List.of(policy1, policy2));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.getAllPolicies(null, "SUPERADMIN");
        assertEquals(2, result.size());
    }

    @Test
    void getAllPolicies_withCustomerRole_returnsOnlyCustomerPolicies() {
        Policy policy1 = new Policy();
        policy1.setId("POL1");
        policy1.setUserId("USER1");
        Policy policy2 = new Policy();
        policy2.setId("POL2");
        policy2.setUserId("USER2");
        when(policyRepository.findByUserId("USER1")).thenReturn(List.of(policy1));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.getAllPolicies("USER1", "CUSTOMER");
        assertEquals(1, result.size());
        assertEquals("POL1", result.get(0).getId());
    }

    @Test
    void getAllPolicies_withInsuranceProviderRole_returnsRelatedPolicies() {
        Policy policy = new Policy();
        policy.setId("POL1");
        OrderedPlan orderedPlan = new OrderedPlan();
        orderedPlan.setId("OP1");
        InsurancePlan insurancePlan = new InsurancePlan();
        insurancePlan.setId("INS1");
        insurancePlan.setProviderId("PROVIDER1");
        orderedPlan.setInsurancePlan(insurancePlan);
        orderedPlan.setPolicy(policy);
        
        when(orderedPlanRepository.findByInsurancePlan_ProviderId("PROVIDER1")).thenReturn(List.of(orderedPlan));
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(orderedPlanRepository.findByPolicyId("POL1")).thenReturn(List.of(orderedPlan));
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.getAllPolicies("PROVIDER1", "INSURANCE_PROVIDER");
        assertEquals(1, result.size());
    }

    @Test
    void getAllPolicies_withUnknownRole_returnsEmptyList() {
        List<PolicyResponseDTO> result = service.getAllPolicies("USER1", "UNKNOWN_ROLE");
        assertEquals(0, result.size());
    }

    @Test
    void searchPoliciesById_whenEmpty_returnsAll() {
        Policy policy = new Policy();
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.searchPoliciesById("", null, "SUPERADMIN");
        assertEquals(1, result.size());
    }

    @Test
    void searchPoliciesById_whenNull_returnsAll() {
        Policy policy = new Policy();
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.searchPoliciesById(null, null, "SUPERADMIN");
        assertEquals(1, result.size());
    }

    @Test
    void searchPoliciesById_whenTerm_callsRepositoryIgnoreCase() {
        Policy policy = new Policy();
        policy.setId("POL1");
        when(policyRepository.findAll()).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.searchPoliciesById("POL", null, "SUPERADMIN");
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
        when(orderedPlanRepository.findByPolicyId("POL1")).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        PolicyResponseDTO result = service.getPolicyById("POL1", null, "SUPERADMIN");
        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void getPolicyById_whenNotFound_returnsNull() {
        when(policyRepository.findById("POL999")).thenReturn(Optional.empty());

        PolicyResponseDTO result = service.getPolicyById("POL999", null, "SUPERADMIN");
        assertNull(result);
    }

    @Test
    void getPolicyById_withSuperadminRole_returnsPolicy() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setUserId("USER1");
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(orderedPlanRepository.findByPolicyId("POL1")).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        PolicyResponseDTO result = service.getPolicyById("POL1", null, "SUPERADMIN");
        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void getPolicyById_withCustomerRole_returnsOwnPolicy() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setUserId("USER1");
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(orderedPlanRepository.findByPolicyId("POL1")).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        PolicyResponseDTO result = service.getPolicyById("POL1", "USER1", "CUSTOMER");
        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void getPolicyById_withCustomerRole_returnsNullForOtherUserPolicy() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setUserId("USER2");
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));

        PolicyResponseDTO result = service.getPolicyById("POL1", "USER1", "CUSTOMER");
        assertNull(result);
    }

    @Test
    void getPolicyById_withInsuranceProviderRole_returnsPolicyWithAccess() {
        Policy policy = new Policy();
        policy.setId("POL1");
        OrderedPlan orderedPlan = new OrderedPlan();
        orderedPlan.setId("OP1");
        InsurancePlan insurancePlan = new InsurancePlan();
        insurancePlan.setId("INS1");
        insurancePlan.setProviderId("PROVIDER1");
        orderedPlan.setInsurancePlan(insurancePlan);
        orderedPlan.setPolicy(policy);
        
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(orderedPlanRepository.findByPolicyId("POL1")).thenReturn(List.of(orderedPlan));
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        PolicyResponseDTO result = service.getPolicyById("POL1", "PROVIDER1", "INSURANCE_PROVIDER");
        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void getPolicyById_withInsuranceProviderRole_returnsNullForNoAccess() {
        Policy policy = new Policy();
        policy.setId("POL1");
        OrderedPlan orderedPlan = new OrderedPlan();
        orderedPlan.setId("OP1");
        InsurancePlan insurancePlan = new InsurancePlan();
        insurancePlan.setId("INS1");
        insurancePlan.setProviderId("PROVIDER2");
        orderedPlan.setInsurancePlan(insurancePlan);
        orderedPlan.setPolicy(policy);
        
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(orderedPlanRepository.findByPolicyId("POL1")).thenReturn(List.of(orderedPlan));

        PolicyResponseDTO result = service.getPolicyById("POL1", "PROVIDER1", "INSURANCE_PROVIDER");
        assertNull(result);
    }

    @Test
    void searchPoliciesById_withUserIdAndRole_filtersCorrectly() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setUserId("USER1");
        when(policyRepository.findByUserId("USER1")).thenReturn(List.of(policy));
        when(orderedPlanRepository.findByPolicyId(any())).thenReturn(new ArrayList<>());
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        List<PolicyResponseDTO> result = service.searchPoliciesById("POL", "USER1", "CUSTOMER");
        assertEquals(1, result.size());
    }

    @Test
    void payPolicy_whenFound_returnsPolicy() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStatus("CREATED");
        List<OrderedPlan> orderedPlans = new ArrayList<>();
        policy.setOrderedPlans(orderedPlans);
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(orderedPlanRestService.mapToResponseDTO(any())).thenReturn(null);

        PayPolicyRequestDTO dto = new PayPolicyRequestDTO();
        dto.setId("POL1");

        PolicyResponseDTO result = service.payPolicy(dto);
        assertNotNull(result);
        assertEquals("CREATED", result.getStatus());
    }

    @Test
    void payPolicy_whenExpired_throwsException() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStatus("EXPIRED");
        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));

        PayPolicyRequestDTO dto = new PayPolicyRequestDTO();
        dto.setId("POL1");

        assertThrows(IllegalArgumentException.class, () -> service.payPolicy(dto));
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
