package apap.ti._5.Insurance_2306203873_be.restclient;

import apap.ti._5.Insurance_2306203873_be.model.Policy;
import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.bill.BillResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BillServiceClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private BillServiceClient billServiceClient;

    private Policy testPolicy;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(billServiceClient, "accommodationServiceBaseUrl", "http://localhost:8084");
        ReflectionTestUtils.setField(billServiceClient, "accommodationApiKey", "test-api-key");

        testPolicy = Policy.builder()
                .id("POL1")
                .userId("USER1")
                .bookingId("BOOK1")
                .totalPrice(100000)
                .totalCoverage(500000)
                .status("CREATED")
                .startDate(LocalDate.now())
                .build();
    }

    @Test
    void createBillForPolicy_whenValid_returnsBillResponseDTO() {
        BillResponseDTO billResponse = new BillResponseDTO();
        billResponse.setBillID("BILL1");
        billResponse.setServiceName("Insurance");
        billResponse.setServiceReferenceId("POL1");

        BaseResponseDTO<BillResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setStatus(200);
        baseResponse.setMessage("Success");
        baseResponse.setData(billResponse);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        BillResponseDTO result = billServiceClient.createBillForPolicy(testPolicy);

        assertNotNull(result);
        assertEquals("BILL1", result.getBillID());
        assertEquals("Insurance", result.getServiceName());
        assertEquals("POL1", result.getServiceReferenceId());
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void createBillForPolicy_whenPolicyIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            billServiceClient.createBillForPolicy(null);
        });
    }

    @Test
    void createBillForPolicy_whenTotalPriceIsNull_throwsIllegalStateException() {
        testPolicy.setTotalPrice(null);

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.createBillForPolicy(testPolicy);
        });
    }

    @Test
    void createBillForPolicy_whenTotalPriceIsZero_throwsIllegalStateException() {
        testPolicy.setTotalPrice(0);

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.createBillForPolicy(testPolicy);
        });
    }

    @Test
    void createBillForPolicy_whenResponseNotSuccessful_throwsIllegalStateException() {
        BaseResponseDTO<BillResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setStatus(400);
        baseResponse.setMessage("Bad Request");

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.createBillForPolicy(testPolicy);
        });
    }

    @Test
    void createBillForPolicy_whenResponseBodyIsNull_throwsIllegalStateException() {
        ResponseEntity<BaseResponseDTO<BillResponseDTO>> responseEntity =
                new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.createBillForPolicy(testPolicy);
        });
    }

    @Test
    void createBillForPolicy_whenDataIsNull_throwsIllegalStateException() {
        BaseResponseDTO<BillResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setStatus(200);
        baseResponse.setData(null);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.createBillForPolicy(testPolicy);
        });
    }

    @Test
    void createBillForPolicy_whenRestClientException_throwsIllegalStateException() {
        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.createBillForPolicy(testPolicy);
        });
    }

    @Test
    void findBillForPolicy_whenValid_returnsBillResponseDTO() {
        String authorizationHeader = "Bearer token";
        String policyId = "POL1";

        BillResponseDTO bill1 = new BillResponseDTO();
        bill1.setBillID("BILL1");
        bill1.setServiceName("Insurance");
        bill1.setServiceReferenceId("POL1");

        BillResponseDTO bill2 = new BillResponseDTO();
        bill2.setBillID("BILL2");
        bill2.setServiceName("Other");
        bill2.setServiceReferenceId("OTHER1");

        List<BillResponseDTO> bills = Arrays.asList(bill1, bill2);

        BaseResponseDTO<List<BillResponseDTO>> baseResponse = new BaseResponseDTO<>();
        baseResponse.setStatus(200);
        baseResponse.setData(bills);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        BillResponseDTO result = billServiceClient.findBillForPolicy(authorizationHeader, policyId);

        assertNotNull(result);
        assertEquals("BILL1", result.getBillID());
        assertEquals("Insurance", result.getServiceName());
        assertEquals("POL1", result.getServiceReferenceId());
    }

    @Test
    void findBillForPolicy_whenBillNotFound_returnsNull() {
        String authorizationHeader = "Bearer token";
        String policyId = "POL999";

        BillResponseDTO bill1 = new BillResponseDTO();
        bill1.setBillID("BILL1");
        bill1.setServiceName("Insurance");
        bill1.setServiceReferenceId("POL1");

        List<BillResponseDTO> bills = Collections.singletonList(bill1);

        BaseResponseDTO<List<BillResponseDTO>> baseResponse = new BaseResponseDTO<>();
        baseResponse.setStatus(200);
        baseResponse.setData(bills);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        BillResponseDTO result = billServiceClient.findBillForPolicy(authorizationHeader, policyId);

        assertNull(result);
    }

    @Test
    void findBillForPolicy_whenAuthorizationHeaderIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            billServiceClient.findBillForPolicy(null, "POL1");
        });
    }

    @Test
    void findBillForPolicy_whenAuthorizationHeaderIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            billServiceClient.findBillForPolicy("   ", "POL1");
        });
    }

    @Test
    void findBillForPolicy_whenResponseNotSuccessful_throwsIllegalStateException() {
        String authorizationHeader = "Bearer token";
        String policyId = "POL1";

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> responseEntity =
                new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.findBillForPolicy(authorizationHeader, policyId);
        });
    }

    @Test
    void findBillForPolicy_whenResponseBodyIsNull_throwsIllegalStateException() {
        String authorizationHeader = "Bearer token";
        String policyId = "POL1";

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> responseEntity =
                new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.findBillForPolicy(authorizationHeader, policyId);
        });
    }

    @Test
    void findBillForPolicy_whenBillsListIsNull_returnsNull() {
        String authorizationHeader = "Bearer token";
        String policyId = "POL1";

        BaseResponseDTO<List<BillResponseDTO>> baseResponse = new BaseResponseDTO<>();
        baseResponse.setStatus(200);
        baseResponse.setData(null);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        BillResponseDTO result = billServiceClient.findBillForPolicy(authorizationHeader, policyId);

        assertNull(result);
    }

    @Test
    void findBillForPolicy_whenRestClientException_throwsIllegalStateException() {
        String authorizationHeader = "Bearer token";
        String policyId = "POL1";

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        assertThrows(IllegalStateException.class, () -> {
            billServiceClient.findBillForPolicy(authorizationHeader, policyId);
        });
    }

    @Test
    void findBillForPolicy_whenServiceNameCaseInsensitive_returnsBill() {
        String authorizationHeader = "Bearer token";
        String policyId = "POL1";

        BillResponseDTO bill1 = new BillResponseDTO();
        bill1.setBillID("BILL1");
        bill1.setServiceName("insurance"); // lowercase
        bill1.setServiceReferenceId("POL1");

        List<BillResponseDTO> bills = Collections.singletonList(bill1);

        BaseResponseDTO<List<BillResponseDTO>> baseResponse = new BaseResponseDTO<>();
        baseResponse.setStatus(200);
        baseResponse.setData(bills);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        BillResponseDTO result = billServiceClient.findBillForPolicy(authorizationHeader, policyId);

        assertNotNull(result);
        assertEquals("BILL1", result.getBillID());
    }
}

