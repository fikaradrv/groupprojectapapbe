package apap.ti._5.Insurance_2306203873_be.restclient;

import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VehicleRentalBookingClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private VehicleRentalBookingClient vehicleRentalBookingClient;

    private String authorization;
    private String bookingId;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(vehicleRentalBookingClient, "vehicleRentalServiceBaseUrl", "http://localhost:8085");
        authorization = "Bearer test-token";
        bookingId = "VR000001";
    }

    @Test
    void getSupportedService_returnsRentals() {
        ServiceEnum result = vehicleRentalBookingClient.getSupportedService();
        assertEquals(ServiceEnum.RENTALS, result);
    }

    @Test
    void validate_whenValid_succeeds() throws Exception {
        VehicleRentalBookingClient.VehicleRentalBookingDTO bookingDTO =
                new VehicleRentalBookingClient.VehicleRentalBookingDTO();
        bookingDTO.setId(bookingId);
        bookingDTO.setVehicleId("VEH001");
        bookingDTO.setStatus("UPCOMING");

        // Use reflection to create instance of private static class
        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient$VehicleRentalBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, bookingDTO);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertDoesNotThrow(() -> {
            vehicleRentalBookingClient.validate(bookingId, "USER1", authorization);
        });

        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void validate_whenBookingIdIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate(null, "USER1", authorization);
        });
    }

    @Test
    void validate_whenBookingIdIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate("   ", "USER1", authorization);
        });
    }

    @Test
    void validate_whenAuthorizationIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate(bookingId, "USER1", null);
        });
    }

    @Test
    void validate_whenAuthorizationIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate(bookingId, "USER1", "   ");
        });
    }

    @Test
    void validate_whenResponseNotSuccessful_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.NOT_FOUND);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate(bookingId, "USER1", authorization);
        });
    }

    @Test
    void validate_whenResponseBodyIsNull_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate(bookingId, "USER1", authorization);
        });
    }

    @Test
    void validate_whenDataIsNull_throwsIllegalArgumentException() throws Exception {
        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient$VehicleRentalBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, (Object) null);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate(bookingId, "USER1", authorization);
        });
    }

    @Test
    void validate_whenRestClientException_throwsIllegalArgumentException() {
        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.validate(bookingId, "USER1", authorization);
        });
    }

    @Test
    void getAllBookings_whenValid_returnsListOfBookings() throws Exception {
        VehicleRentalBookingClient.VehicleRentalBookingDTO booking1 =
                new VehicleRentalBookingClient.VehicleRentalBookingDTO();
        booking1.setId("VR000001");
        booking1.setVehicleId("VEH001");
        booking1.setStatus("UPCOMING");

        VehicleRentalBookingClient.VehicleRentalBookingDTO booking2 =
                new VehicleRentalBookingClient.VehicleRentalBookingDTO();
        booking2.setId("VR000002");
        booking2.setVehicleId("VEH002");
        booking2.setStatus("ONGOING");

        List<VehicleRentalBookingClient.VehicleRentalBookingDTO> bookings = Arrays.asList(booking1, booking2);

        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient$VehicleRentalBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, bookings);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<VehicleRentalBookingClient.VehicleRentalBookingDTO> result = 
                vehicleRentalBookingClient.getAllBookings(authorization);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("VR000001", result.get(0).getId());
        assertEquals("VR000002", result.get(1).getId());
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void getAllBookings_whenAuthorizationIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.getAllBookings(null);
        });
    }

    @Test
    void getAllBookings_whenAuthorizationIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.getAllBookings("   ");
        });
    }


    @Test
    void getAllBookings_whenResponseNotSuccessful_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.getAllBookings(authorization);
        });
        
        assertTrue(exception.getMessage().contains("Failed to fetch bookings from vehicle rental service"));
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void getAllBookings_whenResponseBodyIsNull_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.getAllBookings(authorization);
        });
        
        assertTrue(exception.getMessage().contains("Failed to fetch bookings from vehicle rental service"));
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void getAllBookings_whenDataIsNull_throwsIllegalArgumentException() throws Exception {
        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient$VehicleRentalBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, (Object) null);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.getAllBookings(authorization);
        });
        
        assertTrue(exception.getMessage().contains("Failed to fetch bookings from vehicle rental service"));
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void getAllBookings_whenRestClientException_throwsIllegalArgumentException() {
        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vehicleRentalBookingClient.getAllBookings(authorization);
        });
        
        assertTrue(exception.getMessage().contains("Failed to fetch bookings from vehicle rental service"));
        assertTrue(exception.getMessage().contains("Connection error"));
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void getAllBookings_whenEmptyList_returnsEmptyList() throws Exception {
        List<VehicleRentalBookingClient.VehicleRentalBookingDTO> emptyList = Collections.emptyList();

        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.VehicleRentalBookingClient$VehicleRentalBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, emptyList);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<VehicleRentalBookingClient.VehicleRentalBookingDTO> result = 
                vehicleRentalBookingClient.getAllBookings(authorization);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }
}

