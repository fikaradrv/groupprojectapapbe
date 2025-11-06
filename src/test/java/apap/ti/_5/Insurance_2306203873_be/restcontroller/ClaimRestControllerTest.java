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
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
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
    void createClaim_returnsCreated() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .status("WAITING_FOR_REVIEW")
                .build();
        
        when(claimRestService.createClaim(any(CreateClaimRequestDTO.class)))
                .thenReturn(responseDTO);

        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        mockMvc.perform(post("/api/claims/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    void getAllClaims_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .build();
        
        when(claimRestService.getAllClaims(null, null))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/claims").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    void getAllClaims_withFilters_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .build();
        
        when(claimRestService.getAllClaims("WAITING_FOR_REVIEW", "INS1"))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/claims")
                        .param("status", "WAITING_FOR_REVIEW")
                        .param("insurancePlanId", "INS1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    void processClaim_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .status("ACCEPTED")
                .build();
        
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        when(claimRestService.processClaim(any(ProcessClaimRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/claims/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1-OP1-CLAIM1"));
    }

    @Test
    void getClaimById_returnsOk() throws Exception {
        ClaimResponseDTO responseDTO = ClaimResponseDTO.builder()
                .id("POL1-OP1-CLAIM1")
                .build();
        
        when(claimRestService.getClaimById("POL1-OP1-CLAIM1"))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/claims/POL1-OP1-CLAIM1").accept(MediaType.APPLICATION_JSON))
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
    void createClaim_withValidationError_returnsBadRequest() throws Exception {
        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        // Missing required fields to trigger validation error

        mockMvc.perform(post("/api/claims/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void processClaim_withValidationError_returnsBadRequest() throws Exception {
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        // Missing required fields to trigger validation error

        mockMvc.perform(put("/api/claims/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createClaim_withIllegalArgumentException_returnsBadRequest() throws Exception {
        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        when(claimRestService.createClaim(any(CreateClaimRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Ordered plan not found"));

        mockMvc.perform(post("/api/claims/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void processClaim_withIllegalArgumentException_returnsBadRequest() throws Exception {
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        when(claimRestService.processClaim(any(ProcessClaimRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Claim not found"));

        mockMvc.perform(put("/api/claims/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAllClaims_withException_returnsInternalServerError() throws Exception {
        when(claimRestService.getAllClaims(null, null))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/claims").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void createClaim_withException_returnsInternalServerError() throws Exception {
        CreateClaimRequestDTO req = new CreateClaimRequestDTO();
        req.setOrderedPlanId("POL1-OP1");
        req.setProof("proof");

        when(claimRestService.createClaim(any(CreateClaimRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/claims/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void processClaim_withException_returnsInternalServerError() throws Exception {
        ProcessClaimRequestDTO req = new ProcessClaimRequestDTO();
        req.setClaimId("POL1-OP1-CLAIM1");
        req.setDecision("ACCEPT");
        req.setAcceptanceNote("Note");

        when(claimRestService.processClaim(any(ProcessClaimRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/api/claims/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void getClaimById_withIllegalArgumentException_returnsNotFound() throws Exception {
        when(claimRestService.getClaimById("POL1-OP1-CLAIM999"))
                .thenThrow(new IllegalArgumentException("Claim not found"));

        mockMvc.perform(get("/api/claims/POL1-OP1-CLAIM999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getClaimById_withException_returnsInternalServerError() throws Exception {
        when(claimRestService.getClaimById("POL1-OP1-CLAIM1"))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/claims/POL1-OP1-CLAIM1").accept(MediaType.APPLICATION_JSON))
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
}
