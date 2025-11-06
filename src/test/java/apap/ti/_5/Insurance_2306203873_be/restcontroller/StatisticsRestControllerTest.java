package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.response.statistics.OrderedPlanStatisticsResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.StatisticsRestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;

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
    void orderedPlans_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(3)
                .service("ALL")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(anyInt(), anyString()))
                .thenReturn(response);

        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .param("months", "3").param("service", "ALL")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodMonths").value(3))
                .andExpect(jsonPath("$.service").value("ALL"));
    }

    @Test
    void orderedPlans_withDefaultParams_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(3)
                .service("ALL")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(anyInt(), anyString()))
                .thenReturn(response);

        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodMonths").value(3))
                .andExpect(jsonPath("$.service").value("ALL"));
    }

    @Test
    void orderedPlans_with6Months_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(6)
                .service("ALL")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(6, "ALL"))
                .thenReturn(response);

        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .param("months", "6")
                        .param("service", "ALL")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodMonths").value(6));
    }

    @Test
    void orderedPlans_with12Months_returnsOk() throws Exception {
        OrderedPlanStatisticsResponseDTO response = OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(12)
                .service("FLIGHT")
                .points(new ArrayList<>())
                .build();
        
        when(statisticsRestService.getOrderedPlanStatistics(12, "FLIGHT"))
                .thenReturn(response);

        mockMvc.perform(get("/api/statistics/ordered-plans")
                        .param("months", "12")
                        .param("service", "FLIGHT")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodMonths").value(12))
                .andExpect(jsonPath("$.service").value("FLIGHT"));
    }
}
