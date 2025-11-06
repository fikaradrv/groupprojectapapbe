package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.OrderedPlanRestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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
    void getById_whenFound_returnsOk() throws Exception {
        OrderedPlanResponseDTO responseDTO = OrderedPlanResponseDTO.builder()
                .id("POL1-OP1")
                .build();
        
        when(orderedPlanRestService.getOrderedPlanById("POL1-OP1"))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/orderedplans/POL1-OP1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1-OP1"));
    }

    @Test
    void getById_whenNotFound_returnsNotFound() throws Exception {
        when(orderedPlanRestService.getOrderedPlanById("POL1-OP999")).thenReturn(null);

        mockMvc.perform(get("/api/orderedplans/POL1-OP999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
