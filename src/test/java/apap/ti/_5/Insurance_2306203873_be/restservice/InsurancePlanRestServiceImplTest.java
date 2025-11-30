package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.CreateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.UpdateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.DeleteInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.insuranceplan.InsurancePlanResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InsurancePlanRestServiceImplTest {

    @Mock
    private InsurancePlanRepository insurancePlanRepository;

    @Mock
    private OrderedPlanRepository orderedPlanRepository;

    @InjectMocks
    private InsurancePlanRestServiceImpl service;

    @Test
    void createInsurancePlan_generatesId() {
        when(insurancePlanRepository.count()).thenReturn(0L);
        when(insurancePlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreateInsurancePlanRequestDTO dto = new CreateInsurancePlanRequestDTO();
        dto.setPlanName("Plan 1");
        dto.setPrice(100000);
        dto.setCoverage(500000);
        dto.setCoverageDetails("Details");
        dto.setApplicableService(List.of(ServiceEnum.FLIGHT));
        dto.setExpiredByDays(30);

        InsurancePlanResponseDTO result = service.createInsurancePlan(dto, "PROV1");
        assertNotNull(result);
        assertEquals("INS1", result.getId());
        assertEquals("PROV1", result.getProviderId());
    }

    @Test
    void getAllInsurancePlans_returnsList() {
        when(insurancePlanRepository.findAllByDeletedAtIsNull())
                .thenReturn(List.of(new InsurancePlan()));

        List<InsurancePlanResponseDTO> result = service.getAllInsurancePlans();
        assertEquals(1, result.size());
    }

    @Test
    void searchInsurancePlansById_whenEmpty_returnsAll() {
        when(insurancePlanRepository.findAllByDeletedAtIsNull()).thenReturn(List.of(new InsurancePlan()));
        List<InsurancePlanResponseDTO> result = service.searchInsurancePlansById("");
        assertEquals(1, result.size());
    }

    @Test
    void searchInsurancePlansById_whenNull_returnsAll() {
        when(insurancePlanRepository.findAllByDeletedAtIsNull()).thenReturn(List.of(new InsurancePlan()));
        List<InsurancePlanResponseDTO> result = service.searchInsurancePlansById(null);
        assertEquals(1, result.size());
    }

    @Test
    void searchInsurancePlansById_whenTerm_callsRepositoryIgnoreCase() {
        when(insurancePlanRepository.findByIdContainingIgnoreCaseAndDeletedAtIsNull("INS"))
                .thenReturn(List.of(new InsurancePlan()));
        List<InsurancePlanResponseDTO> result = service.searchInsurancePlansById("INS");
        assertEquals(1, result.size());
    }

    @Test
    void getInsurancePlansByService_filtersByService() {
        InsurancePlan plan = new InsurancePlan();
        plan.setApplicableService(List.of(ServiceEnum.FLIGHT));
        when(insurancePlanRepository.findAllByDeletedAtIsNull()).thenReturn(List.of(plan));

        List<InsurancePlanResponseDTO> result = service.getInsurancePlansByService(ServiceEnum.FLIGHT);
        assertEquals(1, result.size());
    }

    @Test
    void getInsuranceById_whenFound_returnsDto() {
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS1")).thenReturn(Optional.of(plan));

        InsurancePlanResponseDTO result = service.getInsuranceById("INS1");
        assertNotNull(result);
        assertEquals("INS1", result.getId());
    }

    @Test
    void getInsuranceById_whenNotFound_returnsNull() {
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS999")).thenReturn(Optional.empty());

        InsurancePlanResponseDTO result = service.getInsuranceById("INS999");
        assertNull(result);
    }

    @Test
    void updateInsurancePlan_whenFound_updatesAndReturns() {
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS1")).thenReturn(Optional.of(plan));
        when(insurancePlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UpdateInsurancePlanRequestDTO dto = new UpdateInsurancePlanRequestDTO();
        dto.setPlanName("Updated");

        InsurancePlanResponseDTO result = service.updateInsurancePlan("INS1", dto);
        assertNotNull(result);
    }

    @Test
    void updateInsurancePlan_whenNotFound_returnsNull() {
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS999")).thenReturn(Optional.empty());

        UpdateInsurancePlanRequestDTO dto = new UpdateInsurancePlanRequestDTO();
        InsurancePlanResponseDTO result = service.updateInsurancePlan("INS999", dto);
        assertNull(result);
    }

    @Test
    void deleteInsurancePlan_whenFound_returnsTrue() {
        InsurancePlan plan = new InsurancePlan();
        plan.setId("INS1");
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS1")).thenReturn(Optional.of(plan));
        when(orderedPlanRepository.findByInsurancePlan_IdAndExpiredDateAfter(eq("INS1"), any(java.time.LocalDate.class))).thenReturn(List.of());
        when(insurancePlanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DeleteInsurancePlanRequestDTO dto = new DeleteInsurancePlanRequestDTO();
        dto.setId("INS1");

        boolean result = service.deleteInsurancePlan(dto);
        assertTrue(result);
    }

    @Test
    void deleteInsurancePlan_whenNotFound_returnsFalse() {
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS999")).thenReturn(Optional.empty());

        DeleteInsurancePlanRequestDTO dto = new DeleteInsurancePlanRequestDTO();
        dto.setId("INS999");

        boolean result = service.deleteInsurancePlan(dto);
        assertFalse(result);
    }

    @Test
    void getInsurancePlanCount_returnsCount() {
        when(insurancePlanRepository.countByDeletedAtIsNull()).thenReturn(5L);
        long result = service.getInsurancePlanCount();
        assertEquals(5L, result);
    }
}
