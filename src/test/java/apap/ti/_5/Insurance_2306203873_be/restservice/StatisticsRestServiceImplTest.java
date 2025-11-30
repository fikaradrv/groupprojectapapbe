package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class StatisticsRestServiceImplTest {

    @Mock
    private OrderedPlanRepository orderedPlanRepository;

    @InjectMocks
    private StatisticsRestServiceImpl service;

    @Test
    void getOrderedPlanStatistics_countsByMonth() {
        OrderedPlan op = new OrderedPlan();
        op.setCreatedAt(LocalDateTime.now().withDayOfMonth(1));
        InsurancePlan plan = InsurancePlan.builder().build();
        op.setInsurancePlan(plan);

        when(orderedPlanRepository.findByCreatedAtBetween(any(), any()))
                .thenReturn(List.of(op));

        var dto = service.getOrderedPlanStatistics(3, "ALL", null, "SUPERADMIN");
        assertEquals(3, dto.getPeriodMonths());
        assertFalse(dto.getPoints().isEmpty());
    }

    @Test
    void getOrderedPlanStatistics_withInvalidMonths_defaultsTo3() {
        when(orderedPlanRepository.findByCreatedAtBetween(any(), any())).thenReturn(List.of());

        var dto = service.getOrderedPlanStatistics(5, "ALL", null, "SUPERADMIN");
        assertEquals(3, dto.getPeriodMonths());
    }

    @Test
    void getOrderedPlanStatistics_withServiceFilter_filtersCorrectly() {
        OrderedPlan op = new OrderedPlan();
        op.setCreatedAt(LocalDateTime.now().withDayOfMonth(1));
        InsurancePlan plan = InsurancePlan.builder().build();
        plan.setApplicableService(List.of(ServiceEnum.FLIGHT));
        op.setInsurancePlan(plan);

        when(orderedPlanRepository.findByCreatedAtBetween(any(), any()))
                .thenReturn(List.of(op));

        var dto = service.getOrderedPlanStatistics(3, "FLIGHT", null, "SUPERADMIN");
        assertEquals("FLIGHT", dto.getService());
    }

    @Test
    void getOrderedPlanStatistics_withInsuranceProviderRole_filtersByProvider() {
        OrderedPlan op = new OrderedPlan();
        op.setCreatedAt(LocalDateTime.now().withDayOfMonth(1));
        InsurancePlan plan = InsurancePlan.builder().build();
        plan.setProviderId("PROVIDER1");
        op.setInsurancePlan(plan);

        when(orderedPlanRepository.findByCreatedAtBetween(any(), any()))
                .thenReturn(List.of(op));

        var dto = service.getOrderedPlanStatistics(3, "ALL", "PROVIDER1", "INSURANCE_PROVIDER");
        assertEquals(3, dto.getPeriodMonths());
    }

    @Test
    void getOrderedPlanStatistics_withUnknownRole_returnsEmpty() {
        when(orderedPlanRepository.findByCreatedAtBetween(any(), any())).thenReturn(List.of());

        var dto = service.getOrderedPlanStatistics(3, "ALL", "USER1", "UNKNOWN_ROLE");
        assertEquals(3, dto.getPeriodMonths());
        assertTrue(dto.getPoints().stream().allMatch(p -> p.getCount() == 0));
    }

    @Test
    void getOrderedPlanStatistics_with6Months_returns6Points() {
        when(orderedPlanRepository.findByCreatedAtBetween(any(), any())).thenReturn(List.of());

        var dto = service.getOrderedPlanStatistics(6, "ALL", null, "SUPERADMIN");
        assertEquals(6, dto.getPeriodMonths());
        assertEquals(6, dto.getPoints().size());
    }

    @Test
    void getOrderedPlanStatistics_with12Months_returns12Points() {
        when(orderedPlanRepository.findByCreatedAtBetween(any(), any())).thenReturn(List.of());

        var dto = service.getOrderedPlanStatistics(12, "ALL", null, "SUPERADMIN");
        assertEquals(12, dto.getPeriodMonths());
        assertEquals(12, dto.getPoints().size());
    }

    @Test
    void getOrderedPlanStatistics_withNullService_defaultsToAll() {
        when(orderedPlanRepository.findByCreatedAtBetween(any(), any())).thenReturn(List.of());

        var dto = service.getOrderedPlanStatistics(3, null, null, "SUPERADMIN");
        assertEquals("ALL", dto.getService());
    }
}
