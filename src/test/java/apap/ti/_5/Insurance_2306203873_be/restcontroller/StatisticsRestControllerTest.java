package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.response.statistics.OrderedPlanStatisticsResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.StatisticsRestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class StatisticsRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatisticsRestService statisticsRestService;

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void orderedPlans_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(3)
                .service("ALL")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(anyInt(), anyString(), anyString(), anyString()))
                .thenReturn(response);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .requestAttr("userId", userId)
                        .param("months", "3").param("service", "ALL")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.periodMonths").value(3))
                .andExpect(jsonPath("$.data.service").value("ALL"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void orderedPlans_withDefaultParams_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(3)
                .service("ALL")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(anyInt(), anyString(), anyString(), anyString()))
                .thenReturn(response);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.periodMonths").value(3))
                .andExpect(jsonPath("$.data.service").value("ALL"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void orderedPlans_with6Months_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(6)
                .service("ALL")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(eq(6), eq("ALL"), anyString(), anyString()))
                .thenReturn(response);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .requestAttr("userId", userId)
                        .param("months", "6")
                        .param("service", "ALL")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.periodMonths").value(6));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void orderedPlans_with12Months_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(12)
                .service("FLIGHT")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(eq(12), eq("FLIGHT"), anyString(), anyString()))
                .thenReturn(response);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .requestAttr("userId", userId)
                        .param("months", "12")
                        .param("service", "FLIGHT")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.periodMonths").value(12))
                .andExpect(jsonPath("$.data.service").value("FLIGHT"));
    }

    @Test
    @WithMockUser(roles = "INSURANCE_PROVIDER")
    void orderedPlans_withInsuranceProviderRole_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(3)
                .service("ALL")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(anyInt(), anyString(), anyString(), anyString()))
                .thenReturn(response);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void orderedPlans_withUnauthorizedRole_returnsForbidden() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void orderedPlans_withException_returnsInternalServerError() throws Exception {
        when(statisticsRestService.getOrderedPlanStatistics(anyInt(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
