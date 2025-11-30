package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.OrderedPlanRestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class OrderedPlanRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderedPlanRestService orderedPlanRestService;

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getById_whenFound_returnsOk() throws Exception {
        OrderedPlanResponseDTO responseDTO = OrderedPlanResponseDTO.builder()
                .id("POL1-OP1")
                .build();
        
        when(orderedPlanRestService.getOrderedPlanById(eq("POL1-OP1"), any(), any()))
                .thenReturn(responseDTO);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/orderedplans/POL1-OP1")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1-OP1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getById_whenNotFound_returnsNotFound() throws Exception {
        when(orderedPlanRestService.getOrderedPlanById(eq("POL1-OP999"), any(), any())).thenReturn(null);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/orderedplans/POL1-OP999")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getById_withSuperadminRole_returnsOk() throws Exception {
        OrderedPlanResponseDTO responseDTO = OrderedPlanResponseDTO.builder()
                .id("POL1-OP1")
                .build();
        
        when(orderedPlanRestService.getOrderedPlanById(eq("POL1-OP1"), any(), any()))
                .thenReturn(responseDTO);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/orderedplans/POL1-OP1")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getById_withUnauthorizedRole_returnsForbidden() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/orderedplans/POL1-OP1")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getById_withException_returnsInternalServerError() throws Exception {
        when(orderedPlanRestService.getOrderedPlanById(eq("POL1-OP1"), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/orderedplans/POL1-OP1")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
