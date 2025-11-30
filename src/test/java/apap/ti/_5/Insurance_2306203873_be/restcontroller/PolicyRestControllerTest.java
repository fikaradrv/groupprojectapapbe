package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.CreatePolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.policy.PayPolicyRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.policy.PolicyResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.PolicyRestService;
import apap.ti._5.Insurance_2306203873_be.restservice.BookingValidationService;
import apap.ti._5.Insurance_2306203873_be.restclient.BillServiceClient;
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

    @MockBean
    private BillServiceClient billServiceClient;

    @MockBean
    private BookingValidationService bookingValidationService;

    @MockBean
    private apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient flightBookingClient;

    @MockBean
    private apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient accommodationBookingClient;

    @MockBean
    private apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient vehicleRentalBookingClient;

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllPolicies_withoutSearch_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.getAllPolicies(anyString(), anyString()))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value("POL1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllPolicies_withSearch_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL2")
                .build();
        
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.searchPoliciesById(eq("POL"), anyString(), anyString()))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies")
                        .requestAttr("userId", userId)
                        .param("search", "POL")
                        .accept(MediaType.APPLICATION_JSON))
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
    @WithMockUser(roles = "CUSTOMER")
    void getPolicyDetail_whenFound_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        when(policyRestService.getPolicyById(eq("POL1"), anyString(), anyString()))
                .thenReturn(responseDTO);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies/POL1")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getPolicyDetail_whenNotFound_returnsNotFound() throws Exception {
        when(policyRestService.getPolicyById(eq("POL999"), anyString(), anyString())).thenReturn(null);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies/POL999")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createPolicy_returnsCreated() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        UUID userId = UUID.randomUUID();
        doNothing().when(bookingValidationService).validateBooking(any(), any(), any(), any());
        when(policyRestService.createPolicy(any(CreatePolicyRequestDTO.class), eq(userId.toString())))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/policies/create")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value("POL1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_whenFound_returnsOk() throws Exception {
        PolicyResponseDTO policyResponseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .totalPrice(100000)
                .status("CREATED")
                .build();
        
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenReturn(policyResponseDTO);
        when(billServiceClient.findBillForPolicy(anyString(), eq("POL1")))
                .thenReturn(null); // No bill found

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.policyId").value("POL1"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_whenNotFound_returnsNotFound() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL999");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenReturn(null);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createPolicy_withValidationError_returnsBadRequest() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        // Missing required fields to trigger validation error

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/create")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_withValidationError_returnsBadRequest() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        // Missing required fields to trigger validation error

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createPolicy_withIllegalArgumentException_returnsBadRequest() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        UUID userId = UUID.randomUUID();
        doNothing().when(bookingValidationService).validateBooking(any(), any(), any(), any());
        when(policyRestService.createPolicy(any(CreatePolicyRequestDTO.class), anyString()))
                .thenThrow(new IllegalArgumentException("Invalid insurance plan"));

        mockMvc.perform(post("/api/policies/create")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_withIllegalArgumentException_returnsBadRequest() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Policy already paid"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAllPolicies_withException_returnsInternalServerError() throws Exception {
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.getAllPolicies(anyString(), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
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
    @WithMockUser(roles = "CUSTOMER")
    void createPolicy_withException_returnsInternalServerError() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        UUID userId = UUID.randomUUID();
        doNothing().when(bookingValidationService).validateBooking(any(), any(), any(), any());
        when(policyRestService.createPolicy(any(CreatePolicyRequestDTO.class), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/policies/create")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_withException_returnsInternalServerError() throws Exception {
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    // RBAC Tests
    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getAllPolicies_withSuperadminRole_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.getAllPolicies(anyString(), anyString()))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "INSURANCE_PROVIDER")
    void getAllPolicies_withInsuranceProviderRole_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        doNothing().when(policyRestService).updateExpiredStatus();
        when(policyRestService.getAllPolicies(anyString(), anyString()))
                .thenReturn(List.of(responseDTO));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllPolicies_withUnauthorizedRole_returnsForbidden() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void createPolicy_withSuperadminRole_returnsCreated() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        UUID userId = UUID.randomUUID();
        doNothing().when(bookingValidationService).validateBooking(any(), any(), any(), any());
        when(policyRestService.createPolicy(any(CreatePolicyRequestDTO.class), eq(userId.toString())))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/policies/create")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createPolicy_withUnauthorizedRole_returnsForbidden() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/create")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createPolicy_withNullUserId_returnsUnauthorized() throws Exception {
        CreatePolicyRequestDTO req = new CreatePolicyRequestDTO();
        req.setBookingId("BOOK1");
        req.setService(ServiceEnum.FLIGHT);
        req.setInsurancePlanIds(List.of("INS1"));

        mockMvc.perform(post("/api/policies/create")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(roles = "INSURANCE_PROVIDER")
    void getPolicyDetail_withInsuranceProviderRole_returnsOk() throws Exception {
        PolicyResponseDTO responseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .build();
        
        when(policyRestService.getPolicyById(eq("POL1"), anyString(), anyString()))
                .thenReturn(responseDTO);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies/POL1")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getPolicyDetail_withException_returnsInternalServerError() throws Exception {
        when(policyRestService.getPolicyById(eq("POL1"), anyString(), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/policies/POL1")
                        .requestAttr("userId", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_withPaidBill_returnsOkWithPaidMessage() throws Exception {
        PolicyResponseDTO policyResponseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .totalPrice(100000)
                .status("PAID")
                .build();
        
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        apap.ti._5.Insurance_2306203873_be.restdto.response.bill.BillResponseDTO bill = 
                new apap.ti._5.Insurance_2306203873_be.restdto.response.bill.BillResponseDTO();
        bill.setBillID("BILL1");
        bill.setStatus("PAID");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenReturn(policyResponseDTO);
        when(billServiceClient.findBillForPolicy(anyString(), eq("POL1")))
                .thenReturn(bill);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Policy is already PAID"))
                .andExpect(jsonPath("$.data.billStatus").value("PAID"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_withUnpaidBill_returnsOkWithUnpaidMessage() throws Exception {
        PolicyResponseDTO policyResponseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .totalPrice(100000)
                .status("CREATED")
                .build();
        
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        apap.ti._5.Insurance_2306203873_be.restdto.response.bill.BillResponseDTO bill = 
                new apap.ti._5.Insurance_2306203873_be.restdto.response.bill.BillResponseDTO();
        bill.setBillID("BILL1");
        bill.setStatus("UNPAID");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenReturn(policyResponseDTO);
        when(billServiceClient.findBillForPolicy(anyString(), eq("POL1")))
                .thenReturn(bill);

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Bill is still UNPAID. Please continue payment via Billing Service."))
                .andExpect(jsonPath("$.data.billStatus").value("UNPAID"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void payPolicy_withBillServiceException_returnsOk() throws Exception {
        PolicyResponseDTO policyResponseDTO = PolicyResponseDTO.builder()
                .id("POL1")
                .totalPrice(100000)
                .status("CREATED")
                .build();
        
        PayPolicyRequestDTO req = new PayPolicyRequestDTO();
        req.setId("POL1");

        when(policyRestService.payPolicy(any(PayPolicyRequestDTO.class)))
                .thenReturn(policyResponseDTO);
        when(billServiceClient.findBillForPolicy(anyString(), eq("POL1")))
                .thenThrow(new IllegalStateException("Bill service error"));

        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/policies/pay")
                        .requestAttr("userId", userId)
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.billId").doesNotExist());
    }

    // Booking endpoints tests
    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getFlightBookingsForPolicy_returnsOk() throws Exception {
        apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient.FlightBookingDTO booking = 
                new apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient.FlightBookingDTO();
        booking.setId(UUID.randomUUID());
        booking.setFlightId("FL001");
        booking.setStatus(1);

        when(flightBookingClient.getAllBookings(anyString()))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/api/policies/flight-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].code").value("FL001"));
    }

    @Test
    @WithMockUser(roles = "SUPERADMIN")
    void getFlightBookingsForPolicy_withSuperadminRole_returnsOk() throws Exception {
        apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient.FlightBookingDTO booking = 
                new apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient.FlightBookingDTO();
        booking.setId(UUID.randomUUID());
        booking.setFlightId("FL001");
        booking.setStatus(1);

        when(flightBookingClient.getAllBookings(anyString()))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/api/policies/flight-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getFlightBookingsForPolicy_withUnauthorizedRole_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/policies/flight-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getFlightBookingsForPolicy_withException_returnsBadRequest() throws Exception {
        when(flightBookingClient.getAllBookings(anyString()))
                .thenThrow(new IllegalArgumentException("Invalid token"));

        mockMvc.perform(get("/api/policies/flight-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getFlightBookingsForPolicy_withGeneralException_returnsInternalServerError() throws Exception {
        when(flightBookingClient.getAllBookings(anyString()))
                .thenThrow(new RuntimeException("Service error"));

        mockMvc.perform(get("/api/policies/flight-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAccommodationBookingsForPolicy_returnsOk() throws Exception {
        apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient.AccommodationBookingDTO booking = 
                new apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient.AccommodationBookingDTO();
        booking.setBookingID(UUID.randomUUID().toString());
        booking.setPropertyName("Hotel ABC");
        booking.setRoomName("Room 101");
        booking.setStatus(1);
        booking.setStatusName("CONFIRMED");

        when(accommodationBookingClient.getAllBookings(anyString()))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/api/policies/accommodation-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].code").value("Hotel ABC - Room 101"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAccommodationBookingsForPolicy_withRoomTypeName_returnsOk() throws Exception {
        apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient.AccommodationBookingDTO booking = 
                new apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient.AccommodationBookingDTO();
        booking.setBookingID(UUID.randomUUID().toString());
        booking.setPropertyName("Hotel XYZ");
        booking.setRoomTypeName("Deluxe");
        booking.setStatus(1);
        booking.setStatusName("CONFIRMED");

        when(accommodationBookingClient.getAllBookings(anyString()))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/api/policies/accommodation-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].code").value("Hotel XYZ - Deluxe"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAccommodationBookingsForPolicy_withUnauthorizedRole_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/policies/accommodation-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getAccommodationBookingsForPolicy_withException_returnsBadRequest() throws Exception {
        when(accommodationBookingClient.getAllBookings(anyString()))
                .thenThrow(new IllegalArgumentException("Invalid token"));

        mockMvc.perform(get("/api/policies/accommodation-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getVehicleRentalBookingsForPolicy_returnsOk() throws Exception {
        apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient.VehicleRentalBookingDTO booking = 
                new apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient.VehicleRentalBookingDTO();
        booking.setId("VR001");
        booking.setVehicleId("VEH001");
        booking.setStatus("UPCOMING");

        when(vehicleRentalBookingClient.getAllBookings(anyString()))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/api/policies/vehicle-rental-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].code").value("VEH001"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getVehicleRentalBookingsForPolicy_withUnauthorizedRole_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/policies/vehicle-rental-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getVehicleRentalBookingsForPolicy_withException_returnsBadRequest() throws Exception {
        when(vehicleRentalBookingClient.getAllBookings(anyString()))
                .thenThrow(new IllegalArgumentException("Invalid token"));

        mockMvc.perform(get("/api/policies/vehicle-rental-bookings")
                        .header("Authorization", "Bearer token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
