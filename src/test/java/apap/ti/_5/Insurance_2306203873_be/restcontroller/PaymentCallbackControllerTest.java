package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.payment.PaymentCallbackRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.OrderedPlanRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentCallbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PolicyRepository policyRepository;

    @MockBean
    private OrderedPlanRepository orderedPlanRepository;

    @MockBean
    private OrderedPlanRestService orderedPlanRestService;

    private static final String VALID_API_KEY = "bill-service-secret-key-12345";

    @Test
    void handlePaymentCallback_withValidApiKeyAndPaidStatus_updatesPolicy() throws Exception {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStatus("CREATED");
        policy.setUserId("USER1");
        policy.setBookingId("BOOK1");
        policy.setTotalPrice(100000);
        policy.setTotalCoverage(500000);

        OrderedPlan orderedPlan = new OrderedPlan();
        orderedPlan.setId("OP1");
        orderedPlan.setStatus("ORDERED");
        orderedPlan.setPolicy(policy);

        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));
        when(orderedPlanRepository.findByPolicyId("POL1")).thenReturn(List.of(orderedPlan));
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderedPlanRestService.mapToResponseDTO(any(OrderedPlan.class)))
                .thenReturn(new OrderedPlanResponseDTO());

        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        request.setServiceReferenceId("POL1");
        request.setStatus("PAID");

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .header("X-API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1"))
                .andExpect(jsonPath("$.data.status").value("PAID"));

        verify(policyRepository).save(any(Policy.class));
        verify(orderedPlanRepository).saveAll(any());
    }

    @Test
    void handlePaymentCallback_withInvalidApiKey_returnsUnauthorized() throws Exception {
        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        request.setServiceReferenceId("POL1");
        request.setStatus("PAID");

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .header("X-API-Key", "invalid-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        verify(policyRepository, never()).findById(any());
    }

    @Test
    void handlePaymentCallback_withoutApiKey_returnsUnauthorized() throws Exception {
        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        request.setServiceReferenceId("POL1");
        request.setStatus("PAID");

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void handlePaymentCallback_withNonPaidStatus_returnsBadRequest() throws Exception {
        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        request.setServiceReferenceId("POL1");
        request.setStatus("UNPAID");

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .header("X-API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(policyRepository, never()).save(any());
    }

    @Test
    void handlePaymentCallback_withPolicyNotFound_returnsNotFound() throws Exception {
        when(policyRepository.findById("POL999")).thenReturn(Optional.empty());

        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        request.setServiceReferenceId("POL999");
        request.setStatus("PAID");

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .header("X-API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void handlePaymentCallback_withExpiredPolicy_returnsBadRequest() throws Exception {
        Policy policy = new Policy();
        policy.setId("POL1");
        policy.setStatus("EXPIRED");

        when(policyRepository.findById("POL1")).thenReturn(Optional.of(policy));

        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        request.setServiceReferenceId("POL1");
        request.setStatus("PAID");

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .header("X-API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("expired")));

        verify(policyRepository, never()).save(any());
    }

    @Test
    void handlePaymentCallback_withInvalidRequest_returnsBadRequest() throws Exception {
        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        // Missing required fields

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .header("X-API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void handlePaymentCallback_withException_returnsInternalServerError() throws Exception {
        when(policyRepository.findById("POL1")).thenThrow(new RuntimeException("Database error"));

        PaymentCallbackRequestDTO request = new PaymentCallbackRequestDTO();
        request.setServiceReferenceId("POL1");
        request.setStatus("PAID");

        mockMvc.perform(post("/api/insurance/payment/callback")
                        .header("X-API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}

