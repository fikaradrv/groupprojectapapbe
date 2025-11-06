package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.PolicyRestService;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PolicyRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PolicyRestService policyRestService;

    @Test
    void getAllPolicies_withoutSearch_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.getAllPolicies())
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/policies").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("POL1"));
    }

    @Test
    void getAllPolicies_withSearch_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL2")
                .build();
        
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.searchPoliciesById("POL"))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/policies").param("search", "POL").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("POL2"));
    }

    @Test
    void getPolicyCount_returnsOk() throws Exception {
        when(policyRestService.getPolicyCount()).thenReturn(5L);

        mockMvc.perform(get("/api/policies/count").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").value(5));
    }

    @Test
    void getPolicyDetail_whenFound_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        when(policyRestService.getPolicyById("POL1"))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/policies/POL1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1"));
    }

    @Test
    void getPolicyDetail_whenNotFound_returnsNotFound() throws Exception {
        when(policyRestService.getPolicyById("POL999")).thenReturn(null);

        mockMvc.perform(get("/api/policies/POL999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createPolicy_returnsCreated() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setUserId("USER1");
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        when(policyRestService.createPolicy(any(CreatePolicyRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value("POL1"));
    }

    @Test
    void payPolicy_whenFound_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/policies/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1"));
    }

    @Test
    void payPolicy_whenNotFound_returnsNotFound() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL999");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/policies/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createPolicy_withValidationError_returnsBadRequest() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        // Missing required fields to trigger validation error

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void payPolicy_withValidationError_returnsBadRequest() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        // Missing required fields to trigger validation error

        mockMvc.perform(post("/api/policies/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createPolicy_withIllegalArgumentException_returnsBadRequest() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setUserId("USER1");
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        when(policyRestService.createPolicy(any(CreatePolicyRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid insurance plan"));

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void payPolicy_withIllegalArgumentException_returnsBadRequest() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Policy already paid"));

        mockMvc.perform(post("/api/policies/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAllPolicies_withException_returnsInternalServerError() throws Exception {
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.getAllPolicies())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/policies").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void getPolicyCount_withException_returnsInternalServerError() throws Exception {
        when(policyRestService.getPolicyCount())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/policies/count").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void createPolicy_withException_returnsInternalServerError() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setUserId("USER1");
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        when(policyRestService.createPolicy(any(CreatePolicyRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void payPolicy_withException_returnsInternalServerError() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/policies/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
