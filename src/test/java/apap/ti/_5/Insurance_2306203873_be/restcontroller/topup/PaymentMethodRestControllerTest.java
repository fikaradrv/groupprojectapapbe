package apap.ti._5.Insurance_2306203873_be.restcontroller.topup;

import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreatePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeletePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdatePaymentMethodStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.PaymentMethodResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.topup.PaymentMethodRestService;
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
public class PaymentMethodRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PaymentMethodRestService paymentMethodRestService;

    // ========== CREATE PAYMENT METHOD ==========

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createPaymentMethod_whenValid_returnsCreated() throws Exception {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        requestDTO.setMethodName("Credit Card");
        requestDTO.setProvider("Visa");

        PaymentMethodResponseDTO responseDTO = PaymentMethodResponseDTO.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .provider("Visa")
                .status("ACTIVE")
                .build();

        when(paymentMethodRestService.createPaymentMethod(any(CreatePaymentMethodRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/payment-methods/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.methodName").value("Credit Card"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createPaymentMethod_withNonSuperadminRole_returnsForbidden() throws Exception {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        requestDTO.setMethodName("Credit Card");
        requestDTO.setProvider("Visa");

        mockMvc.perform(post("/api/payment-methods/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createPaymentMethod_withValidationError_returnsBadRequest() throws Exception {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        // Missing required fields

        mockMvc.perform(post("/api/payment-methods/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createPaymentMethod_withIllegalArgumentException_returnsConflict() throws Exception {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        requestDTO.setMethodName("Credit Card");
        requestDTO.setProvider("Visa");

        when(paymentMethodRestService.createPaymentMethod(any(CreatePaymentMethodRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Payment method already exists"));

        mockMvc.perform(post("/api/payment-methods/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createPaymentMethod_withException_returnsInternalServerError() throws Exception {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        requestDTO.setMethodName("Credit Card");
        requestDTO.setProvider("Visa");

        when(paymentMethodRestService.createPaymentMethod(any(CreatePaymentMethodRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/payment-methods/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== GET ALL PAYMENT METHODS ==========

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllPaymentMethods_whenValid_returnsOk() throws Exception {
        PaymentMethodResponseDTO responseDTO = PaymentMethodResponseDTO.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .status("ACTIVE")
                .build();

        when(paymentMethodRestService.getAllPaymentMethods((String) any()))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/payment-methods")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllPaymentMethods_withStatusFilter_returnsOk() throws Exception {
        PaymentMethodResponseDTO responseDTO = PaymentMethodResponseDTO.builder()
                .id(UUID.randomUUID())
                .status("ACTIVE")
                .build();

        when(paymentMethodRestService.getAllPaymentMethods("ACTIVE"))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/payment-methods")
                        .param("status", "ACTIVE")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllPaymentMethods_withNonSuperadminRole_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/payment-methods")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllPaymentMethods_withException_returnsInternalServerError() throws Exception {
        when(paymentMethodRestService.getAllPaymentMethods(any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/payment-methods")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== GET ACTIVE PAYMENT METHODS FOR CUSTOMER ==========

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getActivePaymentMethodsForCustomer_whenValid_returnsOk() throws Exception {
        PaymentMethodResponseDTO responseDTO = PaymentMethodResponseDTO.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .status("ACTIVE")
                .build();

        when(paymentMethodRestService.getAllPaymentMethods("ACTIVE"))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/payment-methods/active-list")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getActivePaymentMethodsForCustomer_withSuperadminRole_returnsOk() throws Exception {
        PaymentMethodResponseDTO responseDTO = PaymentMethodResponseDTO.builder()
                .id(UUID.randomUUID())
                .status("ACTIVE")
                .build();

        when(paymentMethodRestService.getAllPaymentMethods("ACTIVE"))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/payment-methods/active-list")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "INSURANCE_PROVIDER")
    void getActivePaymentMethodsForCustomer_withOtherRole_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/payment-methods/active-list")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getActivePaymentMethodsForCustomer_withException_returnsInternalServerError() throws Exception {
        when(paymentMethodRestService.getAllPaymentMethods("ACTIVE"))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/payment-methods/active-list")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== UPDATE PAYMENT METHOD STATUS ==========

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updatePaymentMethodStatus_whenValid_returnsOk() throws Exception {
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setStatus("INACTIVE");

        PaymentMethodResponseDTO responseDTO = PaymentMethodResponseDTO.builder()
                .id(requestDTO.getPaymentMethodId())
                .status("INACTIVE")
                .build();

        when(paymentMethodRestService.updatePaymentMethodStatus(any(UpdatePaymentMethodStatusRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/payment-methods/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void updatePaymentMethodStatus_withNonSuperadminRole_returnsForbidden() throws Exception {
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setStatus("INACTIVE");

        mockMvc.perform(put("/api/payment-methods/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updatePaymentMethodStatus_withValidationError_returnsBadRequest() throws Exception {
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        // Missing required fields

        mockMvc.perform(put("/api/payment-methods/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updatePaymentMethodStatus_withResponseStatusException_returnsError() throws Exception {
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setStatus("INACTIVE");

        when(paymentMethodRestService.updatePaymentMethodStatus(any(UpdatePaymentMethodStatusRequestDTO.class)))
                .thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(put("/api/payment-methods/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updatePaymentMethodStatus_withIllegalArgumentException_returnsBadRequest() throws Exception {
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setStatus("INACTIVE");

        when(paymentMethodRestService.updatePaymentMethodStatus(any(UpdatePaymentMethodStatusRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid status"));

        mockMvc.perform(put("/api/payment-methods/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void updatePaymentMethodStatus_withException_returnsInternalServerError() throws Exception {
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setStatus("INACTIVE");

        when(paymentMethodRestService.updatePaymentMethodStatus(any(UpdatePaymentMethodStatusRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/api/payment-methods/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // ========== DELETE PAYMENT METHOD ==========

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deletePaymentMethod_whenValid_returnsOk() throws Exception {
        DeletePaymentMethodRequestDTO requestDTO = new DeletePaymentMethodRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());

        PaymentMethodResponseDTO responseDTO = PaymentMethodResponseDTO.builder()
                .id(requestDTO.getPaymentMethodId())
                .build();

        when(paymentMethodRestService.deletePaymentMethod(any(DeletePaymentMethodRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(delete("/api/payment-methods/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").exists());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void deletePaymentMethod_withNonSuperadminRole_returnsForbidden() throws Exception {
        DeletePaymentMethodRequestDTO requestDTO = new DeletePaymentMethodRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());

        mockMvc.perform(delete("/api/payment-methods/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deletePaymentMethod_withValidationError_returnsBadRequest() throws Exception {
        DeletePaymentMethodRequestDTO requestDTO = new DeletePaymentMethodRequestDTO();
        // Missing required fields

        mockMvc.perform(delete("/api/payment-methods/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deletePaymentMethod_withResponseStatusException_returnsError() throws Exception {
        DeletePaymentMethodRequestDTO requestDTO = new DeletePaymentMethodRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());

        when(paymentMethodRestService.deletePaymentMethod(any(DeletePaymentMethodRequestDTO.class)))
                .thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(delete("/api/payment-methods/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void deletePaymentMethod_withException_returnsInternalServerError() throws Exception {
        DeletePaymentMethodRequestDTO requestDTO = new DeletePaymentMethodRequestDTO();
        requestDTO.setPaymentMethodId(UUID.randomUUID());

        when(paymentMethodRestService.deletePaymentMethod(any(DeletePaymentMethodRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(delete("/api/payment-methods/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}

