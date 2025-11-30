package apap.ti._5.Insurance_2306203873_be.restcontroller.topup;

import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreateTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeleteTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdateTopUpStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.TopUpTransactionResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.topup.TopUpTransactionRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class TopUpTransactionRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TopUpTransactionRestService topUpTransactionRestService;

    // ========== CREATE TOP-UP TRANSACTION ==========

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createTopUpTransaction_whenValid_returnsCreated() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID paymentMethodId = UUID.randomUUID();
        
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(userId);
        requestDTO.setPaymentMethodId(paymentMethodId);
        requestDTO.setAmount(100000L);

        TopUpTransactionResponseDTO responseDTO = TopUpTransactionResponseDTO.builder()
                .id(UUID.randomUUID())
                .endUserId(userId)
                .amount(100000L)
                .build();

        when(topUpTransactionRestService.createTopUpTransaction(any(CreateTopUpTransactionRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/topups/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").exists());
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createTopUpTransaction_withNonCustomerRole_returnsForbidden() throws Exception {
        UUID userId = UUID.randomUUID();
        
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(userId);
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setAmount(100000L);

        mockMvc.perform(post("/api/topups/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createTopUpTransaction_withMismatchedUserId_returnsForbidden() throws Exception {
        UUID authenticatedUserId = UUID.randomUUID();
        UUID requestUserId = UUID.randomUUID();
        
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(requestUserId);
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setAmount(100000L);

        mockMvc.perform(post("/api/topups/create")
                        .requestAttr("userId", authenticatedUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createTopUpTransaction_withIllegalArgumentException_returnsBadRequest() throws Exception {
        UUID userId = UUID.randomUUID();
        
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(userId);
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setAmount(100000L);

        when(topUpTransactionRestService.createTopUpTransaction(any(CreateTopUpTransactionRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid payment method"));

        mockMvc.perform(post("/api/topups/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createTopUpTransaction_withException_returnsInternalServerError() throws Exception {
        UUID userId = UUID.randomUUID();
        
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(userId);
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setAmount(100000L);

        when(topUpTransactionRestService.createTopUpTransaction(any(CreateTopUpTransactionRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/topups/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== GET ALL TOP-UP TRANSACTIONS ==========

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllTopUpTransactions_whenValid_returnsOk() throws Exception {
        TopUpTransactionResponseDTO responseDTO = TopUpTransactionResponseDTO.builder()
                .id(UUID.randomUUID())
                .amount(100000L)
                .build();

        when(topUpTransactionRestService.getAllTopUpTransactions(null))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/topups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllTopUpTransactions_withStatusFilter_returnsOk() throws Exception {
        TopUpTransactionResponseDTO responseDTO = TopUpTransactionResponseDTO.builder()
                .id(UUID.randomUUID())
                .status("PENDING")
                .build();

        when(topUpTransactionRestService.getAllTopUpTransactions("PENDING"))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/topups")
                        .param("status", "PENDING")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllTopUpTransactions_withNonSuperadminRole_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/topups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllTopUpTransactions_withException_returnsInternalServerError() throws Exception {
        when(topUpTransactionRestService.getAllTopUpTransactions(any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/topups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== GET CUSTOMER TOP-UP TRANSACTIONS ==========

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getCustomerTopUpTransactions_whenValid_returnsOk() throws Exception {
        UUID userId = UUID.randomUUID();
        
        TopUpTransactionResponseDTO responseDTO = TopUpTransactionResponseDTO.builder()
                .id(UUID.randomUUID())
                .endUserId(userId)
                .build();

        when(topUpTransactionRestService.getTopUpTransactionsByCustomer(eq(userId), any()))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/topups/my")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getCustomerTopUpTransactions_withStatusFilter_returnsOk() throws Exception {
        UUID userId = UUID.randomUUID();
        
        TopUpTransactionResponseDTO responseDTO = TopUpTransactionResponseDTO.builder()
                .id(UUID.randomUUID())
                .status("PENDING")
                .build();

        when(topUpTransactionRestService.getTopUpTransactionsByCustomer(eq(userId), eq("PENDING")))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/topups/my")
                        .requestAttr("userId", userId)
                        .param("status", "PENDING")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getCustomerTopUpTransactions_withNonCustomerRole_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/topups/my")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getCustomerTopUpTransactions_withoutUserId_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/topups/my")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getCustomerTopUpTransactions_withException_returnsInternalServerError() throws Exception {
        UUID userId = UUID.randomUUID();
        
        when(topUpTransactionRestService.getTopUpTransactionsByCustomer(eq(userId), any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/topups/my")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== GET TOP-UP TRANSACTION BY ID ==========

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getTopUpTransactionById_whenFound_returnsOk() throws Exception {
        UUID transactionId = UUID.randomUUID();
        
        TopUpTransactionResponseDTO responseDTO = TopUpTransactionResponseDTO.builder()
                .id(transactionId)
                .amount(100000L)
                .build();

        when(topUpTransactionRestService.getTopUpTransactionById(transactionId))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/topups/{id}", transactionId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value(transactionId.toString()));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getTopUpTransactionById_withNonSuperadminRole_returnsForbidden() throws Exception {
        UUID transactionId = UUID.randomUUID();

        mockMvc.perform(get("/api/topups/{id}", transactionId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getTopUpTransactionById_withResponseStatusException_returnsNotFound() throws Exception {
        UUID transactionId = UUID.randomUUID();

        when(topUpTransactionRestService.getTopUpTransactionById(transactionId))
                .thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(get("/api/topups/{id}", transactionId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getTopUpTransactionById_withException_returnsInternalServerError() throws Exception {
        UUID transactionId = UUID.randomUUID();

        when(topUpTransactionRestService.getTopUpTransactionById(transactionId))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/topups/{id}", transactionId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== UPDATE TOP-UP STATUS ==========

    

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void updateTopUpStatus_withNonSuperadminRole_returnsForbidden() throws Exception {
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(UUID.randomUUID());
        requestDTO.setStatus("APPROVED");

        mockMvc.perform(put("/api/topups/update-status")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updateTopUpStatus_withValidationError_returnsBadRequest() throws Exception {
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        // Missing required fields

        mockMvc.perform(put("/api/topups/update-status")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updateTopUpStatus_withResponseStatusException_returnsError() throws Exception {
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(UUID.randomUUID());
        requestDTO.setStatus("APPROVED");

        when(topUpTransactionRestService.updateTopUpStatus(any(UpdateTopUpStatusRequestDTO.class), anyString()))
                .thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid status"));

        mockMvc.perform(put("/api/topups/update-status")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updateTopUpStatus_withIllegalArgumentException_returnsBadRequest() throws Exception {
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(UUID.randomUUID());
        requestDTO.setStatus("APPROVED");

        when(topUpTransactionRestService.updateTopUpStatus(any(UpdateTopUpStatusRequestDTO.class), anyString()))
                .thenThrow(new IllegalArgumentException("Invalid status transition"));

        mockMvc.perform(put("/api/topups/update-status")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ========== DELETE TOP-UP TRANSACTION ==========

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteTopUpTransaction_whenValid_returnsOk() throws Exception {
        DeleteTopUpTransactionRequestDTO requestDTO = new DeleteTopUpTransactionRequestDTO();
        requestDTO.setTransactionId(UUID.randomUUID());

        TopUpTransactionResponseDTO responseDTO = TopUpTransactionResponseDTO.builder()
                .id(requestDTO.getTransactionId())
                .build();

        when(topUpTransactionRestService.deleteTopUpTransaction(any(DeleteTopUpTransactionRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(delete("/api/topups/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").exists());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void deleteTopUpTransaction_withNonSuperadminRole_returnsForbidden() throws Exception {
        DeleteTopUpTransactionRequestDTO requestDTO = new DeleteTopUpTransactionRequestDTO();
        requestDTO.setTransactionId(UUID.randomUUID());

        mockMvc.perform(delete("/api/topups/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteTopUpTransaction_withValidationError_returnsBadRequest() throws Exception {
        DeleteTopUpTransactionRequestDTO requestDTO = new DeleteTopUpTransactionRequestDTO();
        // Missing required fields

        mockMvc.perform(delete("/api/topups/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteTopUpTransaction_withResponseStatusException_returnsError() throws Exception {
        DeleteTopUpTransactionRequestDTO requestDTO = new DeleteTopUpTransactionRequestDTO();
        requestDTO.setTransactionId(UUID.randomUUID());

        when(topUpTransactionRestService.deleteTopUpTransaction(any(DeleteTopUpTransactionRequestDTO.class)))
                .thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(delete("/api/topups/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deleteTopUpTransaction_withException_returnsInternalServerError() throws Exception {
        DeleteTopUpTransactionRequestDTO requestDTO = new DeleteTopUpTransactionRequestDTO();
        requestDTO.setTransactionId(UUID.randomUUID());

        when(topUpTransactionRestService.deleteTopUpTransaction(any(DeleteTopUpTransactionRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(delete("/api/topups/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}

