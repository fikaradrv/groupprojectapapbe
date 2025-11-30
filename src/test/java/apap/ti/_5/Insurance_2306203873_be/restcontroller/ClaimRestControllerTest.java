package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.CreateClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.claim.ProcessClaimRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.claim.ClaimResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.ClaimRestService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ClaimRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClaimRestService claimRestService;

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createClaim_returnsCreated() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .status("WAITING_FOR_REVIEW")
                .build();
        
        when(claimRestService.createClaim(any(CreateClaimRequestDTO.class), anyString(), anyString()))
                .thenReturn(responseDTO);

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/claims/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllClaims_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .build();
        
        when(claimRestService.getAllClaims(any(), any(), any(), any()))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/claims")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllClaims_withFilters_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .build();
        
        when(claimRestService.getAllClaims(eq("WAITING_FOR_REVIEW"), eq("INS1"), any(), any()))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/claims")
                        .requestAttr("userId", userId)
                        .param("status", "WAITING_FOR_REVIEW")
                        .param("insurancePlanId", "INS1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void processClaim_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .status("ACCEPTED")
                .build();
        
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        when(claimRestService.processClaim(any(ProcessClaimRequestDTO.class), anyString(), anyString()))
                .thenReturn(responseDTO);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(put("/api/claims/process")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getClaimById_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .build();
        
        when(claimRestService.getClaimById("POL1-OP1-CLAIM1"))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/claims/POL1-OP1-CLAIM1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    void getClaimCount_returnsOk() throws Exception {
        when(claimRestService.getClaimCount()).thenReturn(10L);

        mockMvc.perform(get("/api/claims/count").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").value(10));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createClaim_withValidationError_returnsBadRequest() throws Exception {
        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        // Missing required fields to trigger validation error

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/claims/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void processClaim_withValidationError_returnsBadRequest() throws Exception {
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        // Missing required fields to trigger validation error

        UUID userId = UUID.randomUUID();
        mockMvc.perform(put("/api/claims/process")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createClaim_withIllegalArgumentException_returnsBadRequest() throws Exception {
        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        when(claimRestService.createClaim(any(CreateClaimRequestDTO.class), anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Ordered plan not found"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/claims/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void processClaim_withIllegalArgumentException_returnsBadRequest() throws Exception {
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        when(claimRestService.processClaim(any(ProcessClaimRequestDTO.class), anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Claim not found"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(put("/api/claims/process")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllClaims_withException_returnsInternalServerError() throws Exception {
        when(claimRestService.getAllClaims(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/claims")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createClaim_withException_returnsInternalServerError() throws Exception {
        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        when(claimRestService.createClaim(any(CreateClaimRequestDTO.class), anyString(), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/claims/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void processClaim_withException_returnsInternalServerError() throws Exception {
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        when(claimRestService.processClaim(any(ProcessClaimRequestDTO.class), anyString(), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(put("/api/claims/process")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getClaimById_withIllegalArgumentException_returnsNotFound() throws Exception {
        when(claimRestService.getClaimById("POL1-OP1-CLAIM999"))
                .thenThrow(new IllegalArgumentException("Claim not found"));

        mockMvc.perform(get("/api/claims/POL1-OP1-CLAIM999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getClaimById_withException_returnsInternalServerError() throws Exception {
        when(claimRestService.getClaimById("POL1-OP1-CLAIM1"))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/claims/POL1-OP1-CLAIM1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void getClaimCount_withException_returnsInternalServerError() throws Exception {
        when(claimRestService.getClaimCount())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/claims/count").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // RBAC Tests
    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createClaim_withSuperadminRole_returnsCreated() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .status("WAITING_FOR_REVIEW")
                .build();
        
        when(claimRestService.createClaim(any(CreateClaimRequestDTO.class), anyString(), anyString()))
                .thenReturn(responseDTO);

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/claims/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createClaim_withUnauthorizedRole_returnsForbidden() throws Exception {
        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/claims/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "INSURANCE_PROVIDER")
    void getAllClaims_withInsuranceProviderRole_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .build();
        
        when(claimRestService.getAllClaims(any(), any(), any(), any()))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/claims")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllClaims_withUnauthorizedRole_returnsForbidden() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/claims")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "INSURANCE_PROVIDER")
    void processClaim_withInsuranceProviderRole_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .status("ACCEPTED")
                .build();
        
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        when(claimRestService.processClaim(any(ProcessClaimRequestDTO.class), anyString(), anyString()))
                .thenReturn(responseDTO);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(put("/api/claims/process")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void processClaim_withUnauthorizedRole_returnsForbidden() throws Exception {
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        UUID userId = UUID.randomUUID();
        mockMvc.perform(put("/api/claims/process")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
