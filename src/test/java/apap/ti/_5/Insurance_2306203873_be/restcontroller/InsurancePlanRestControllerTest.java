package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.CreateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.UpdateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.DeleteInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.insuranceplan.InsurancePlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.InsurancePlanRestService;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class InsurancePlanRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InsurancePlanRestService insurancePlanRestService;

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllInsurancePlans_withoutSearch_returnsOk() throws Exception {
        InsurancePlanResponseDTO responseDTO = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .build();
        
        when(insurancePlanRestService.getAllInsurancePlans())
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/insuranceplans")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("INS1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllInsurancePlans_withSearch_returnsOk() throws Exception {
        InsurancePlanResponseDTO responseDTO = InsurancePlanResponseDTO.builder()
                .id("INS2")
                .build();
        
        when(insurancePlanRestService.searchInsurancePlansById("INS"))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/insuranceplans")
                        .requestAttr("userId", userId)
                        .param("search", "INS")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("INS2"));
    }

    @Test
    void getInsurancePlanCount_returnsOk() throws Exception {
        when(insurancePlanRestService.getInsurancePlanCount()).thenReturn(10L);

        mockMvc.perform(get("/api/insuranceplans/count").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").value(10));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getInsurancePlansByService_returnsOk() throws Exception {
        InsurancePlanResponseDTO responseDTO = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .build();
        
        when(insurancePlanRestService.getInsurancePlansByService(ServiceEnum.FLIGHT))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/insuranceplans/service/FLIGHT")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("INS1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getInsurancePlansDetail_whenFound_returnsOk() throws Exception {
        InsurancePlanResponseDTO responseDTO = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .build();
        
        when(insurancePlanRestService.getInsuranceById("INS1"))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/insuranceplans/INS1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("INS1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getInsurancePlansDetail_whenNotFound_returnsNotFound() throws Exception {
        when(insurancePlanRestService.getInsuranceById("INS999")).thenReturn(null);

        mockMvc.perform(get("/api/insuranceplans/INS999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createInsurancePlan_returnsCreated() throws Exception {
        InsurancePlanResponseDTO responseDTO = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .build();
        
        CreateInsurancePlanRequestDTO req = new CreateInsurancePlanRequestDTO();
        req.setPlanName("Plan 1");
        req.setPrice(100000);
        req.setCoverage(500000);
        req.setCoverageDetails("Details");
        req.setApplicableService(List.of(ServiceEnum.FLIGHT));
        req.setExpiredByDays(30);

        UUID userId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        when(insurancePlanRestService.createInsurancePlan(any(CreateInsurancePlanRequestDTO.class), eq(userId.toString())))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/insuranceplans/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value("INS1"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updateInsurancePlan_whenFound_returnsOk() throws Exception {
        InsurancePlanResponseDTO existingPlan = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .providerId("PROV1")
                .build();
        
        InsurancePlanResponseDTO responseDTO = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .build();
        
        UpdateInsurancePlanRequestDTO req = new UpdateInsurancePlanRequestDTO();
        req.setId("INS1");
        req.setPlanName("Updated Plan");
        req.setPrice(100000);
        req.setCoverage(500000);
        req.setCoverageDetails("Updated Details");
        req.setExpiredByDays(30);
        req.setApplicableService(List.of(ServiceEnum.FLIGHT));

        UUID userId = UUID.randomUUID();
        doReturn(existingPlan).when(insurancePlanRestService).getInsuranceById("INS1");
        when(insurancePlanRestService.updateInsurancePlan(eq("INS1"), any(UpdateInsurancePlanRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/insuranceplans/update")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("INS1"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteInsurancePlan_whenFound_returnsOk() throws Exception {
        InsurancePlanResponseDTO existingPlan = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .providerId("PROV1")
                .build();
        
        DeleteInsurancePlanRequestDTO req = new DeleteInsurancePlanRequestDTO();
        req.setId("INS1");

        UUID userId = UUID.randomUUID();
        doReturn(existingPlan).when(insurancePlanRestService).getInsuranceById("INS1");
        when(insurancePlanRestService.deleteInsurancePlan(any(DeleteInsurancePlanRequestDTO.class))).thenReturn(true);

        mockMvc.perform(delete("/api/insuranceplans/delete")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteInsurancePlan_whenNotFound_returnsNotFound() throws Exception {
        DeleteInsurancePlanRequestDTO req = new DeleteInsurancePlanRequestDTO();
        req.setId("INS999");

        when(insurancePlanRestService.deleteInsurancePlan(any(DeleteInsurancePlanRequestDTO.class))).thenReturn(false);

        mockMvc.perform(delete("/api/insuranceplans/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.data").value(false));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updateInsurancePlan_whenNotFound_returnsNotFound() throws Exception {
        UpdateInsurancePlanRequestDTO req = new UpdateInsurancePlanRequestDTO();
        req.setId("INS999");
        req.setPlanName("Updated Plan");
        req.setPrice(100000);
        req.setCoverage(500000);
        req.setCoverageDetails("Updated Details");
        req.setExpiredByDays(30);
        req.setApplicableService(List.of(ServiceEnum.FLIGHT));

        when(insurancePlanRestService.updateInsurancePlan(eq("INS999"), any(UpdateInsurancePlanRequestDTO.class)))
                .thenReturn(null);

        mockMvc.perform(put("/api/insuranceplans/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createInsurancePlan_withValidationError_returnsBadRequest() throws Exception {
        CreateInsurancePlanRequestDTO req = new CreateInsurancePlanRequestDTO();
        // Missing required fields to trigger validation error

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/insuranceplans/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updateInsurancePlan_withValidationError_returnsBadRequest() throws Exception {
        UpdateInsurancePlanRequestDTO req = new UpdateInsurancePlanRequestDTO();
        // Missing required fields to trigger validation error

        mockMvc.perform(put("/api/insuranceplans/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteInsurancePlan_withValidationError_returnsBadRequest() throws Exception {
        DeleteInsurancePlanRequestDTO req = new DeleteInsurancePlanRequestDTO();
        // Missing required fields to trigger validation error

        mockMvc.perform(delete("/api/insuranceplans/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllInsurancePlans_withException_returnsInternalServerError() throws Exception {
        when(insurancePlanRestService.getAllInsurancePlans())
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/insuranceplans")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void getInsurancePlanCount_withException_returnsInternalServerError() throws Exception {
        when(insurancePlanRestService.getInsurancePlanCount())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/insuranceplans/count").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getInsurancePlansByService_withException_returnsInternalServerError() throws Exception {
        when(insurancePlanRestService.getInsurancePlansByService(ServiceEnum.FLIGHT))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/insuranceplans/service/FLIGHT")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createInsurancePlan_withException_returnsInternalServerError() throws Exception {
        CreateInsurancePlanRequestDTO req = new CreateInsurancePlanRequestDTO();
        req.setPlanName("Plan 1");
        req.setPrice(100000);
        req.setCoverage(500000);
        req.setCoverageDetails("Details");
        req.setApplicableService(List.of(ServiceEnum.FLIGHT));
        req.setExpiredByDays(30);

        UUID userId = UUID.randomUUID();
        when(insurancePlanRestService.createInsurancePlan(any(CreateInsurancePlanRequestDTO.class), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/insuranceplans/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updateInsurancePlan_withException_returnsInternalServerError() throws Exception {
        InsurancePlanResponseDTO existingPlan = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .providerId("PROV1")
                .build();
        
        UpdateInsurancePlanRequestDTO req = new UpdateInsurancePlanRequestDTO();
        req.setId("INS1");
        req.setPlanName("Updated Plan");
        req.setPrice(100000);
        req.setCoverage(500000);
        req.setCoverageDetails("Updated Details");
        req.setExpiredByDays(30);
        req.setApplicableService(List.of(ServiceEnum.FLIGHT));

        UUID userId = UUID.randomUUID();
        doReturn(existingPlan).when(insurancePlanRestService).getInsuranceById("INS1");
        when(insurancePlanRestService.updateInsurancePlan(eq("INS1"), any(UpdateInsurancePlanRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/api/insuranceplans/update")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteInsurancePlan_withException_returnsInternalServerError() throws Exception {
        InsurancePlanResponseDTO existingPlan = InsurancePlanResponseDTO.builder()
                .id("INS1")
                .providerId("PROV1")
                .build();
        
        DeleteInsurancePlanRequestDTO req = new DeleteInsurancePlanRequestDTO();
        req.setId("INS1");

        UUID userId = UUID.randomUUID();
        doReturn(existingPlan).when(insurancePlanRestService).getInsuranceById("INS1");
        when(insurancePlanRestService.deleteInsurancePlan(any(DeleteInsurancePlanRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(delete("/api/insuranceplans/delete")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
