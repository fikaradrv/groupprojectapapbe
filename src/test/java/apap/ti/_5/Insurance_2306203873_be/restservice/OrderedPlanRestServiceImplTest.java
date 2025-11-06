package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.Claim;
import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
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
public class OrderedPlanRestServiceImplTest {

    @Mock
    private OrderedPlanRepository orderedPlanRepository;

    @Mock
    private ClaimRestService claimRestService;

    @InjectMocks
    private OrderedPlanRestServiceImpl service;

    @Test
    void createOrderedPlans_generatesIdsAndDates() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStartDate(LocalDate.now());

        InsurancePlan p1 = InsurancePlan.builder().id("INS1").expiredByDays(10).build();
        when(orderedPlanRepository.countByPolicyId("POL1")).thenReturn(0L);
        when(orderedPlanRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.createOrderedPlans(policy, List.of(p1));
        assertEquals(1, result.size());
        assertTrue(result.get(0).getId().startsWith("POL1-OP"));
        assertNotNull(result.get(0).getExpiredDate());
    }

    @Test
    void createOrderedPlans_withMultiplePlans_generatesSequentialIds() {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStartDate(LocalDate.now());

        InsurancePlan p1 = InsurancePlan.builder().id("INS1").expiredByDays(10).build();
        InsurancePlan p2 = InsurancePlan.builder().id("INS2").expiredByDays(20).build();
        when(orderedPlanRepository.countByPolicyId("POL1")).thenReturn(0L);
        when(orderedPlanRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.createOrderedPlans(policy, List.of(p1, p2));
        assertEquals(2, result.size());
        assertTrue(result.get(0).getId().contains("OP1"));
        assertTrue(result.get(1).getId().contains("OP2"));
    }

    @Test
    void getOrderedPlanById_whenFound_returnsDto() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        op.setInsurancePlan(plan);
        op.setClaims(new ArrayList<>());
        when(orderedPlanRepository.findById("POL1-OP1")).thenReturn(Optional.of(op));

        OrderedPlanResponseDTO result = service.getOrderedPlanById("POL1-OP1");
        assertNotNull(result);
        assertEquals("POL1-OP1", result.getId());
    }

    @Test
    void getOrderedPlanById_whenNotFound_returnsNull() {
        when(orderedPlanRepository.findById("POL1-OP999")).thenReturn(Optional.empty());

        OrderedPlanResponseDTO result = service.getOrderedPlanById("POL1-OP999");
        assertNull(result);
    }

    @Test
    void mapToResponseDTO_includesClaims() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        op.setInsurancePlan(plan);
        Claim claim = new Claim();
        claim.setId("POL1-OP1-CLAIM1");
        op.setClaims(List.of(claim));
        when(claimRestService.mapClaimToResponseDTO(any())).thenReturn(ClaimResponseDTO.builder().id("POL1-OP1-CLAIM1").build());

        OrderedPlanResponseDTO result = service.mapToResponseDTO(op);
        assertNotNull(result);
        assertEquals(1, result.getClaimsCount());
        assertEquals(1, result.getClaims().size());
    }

    @Test
    void mapToResponseDTO_withNullClaims_handlesGracefully() {
        OrderedPlan op = new OrderedPlan();
        op.setId("POL1-OP1");
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        op.setInsurancePlan(plan);
        op.setClaims(null);

        OrderedPlanResponseDTO result = service.mapToResponseDTO(op);
        assertNotNull(result);
        assertEquals(0, result.getClaimsCount());
    }
}
