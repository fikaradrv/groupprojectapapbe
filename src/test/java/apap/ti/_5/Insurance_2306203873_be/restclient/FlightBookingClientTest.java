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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FlightBookingClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private FlightBookingClient flightBookingClient;

    private String authorization;
    private UUID bookingId;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(flightBookingClient, "flightServiceBaseUrl", "http://localhost:8083");
        authorization = "Bearer test-token";
        bookingId = UUID.randomUUID();
    }

    @Test
    void getSupportedService_returnsFlight() {
        ServiceEnum result = flightBookingClient.getSupportedService();
        assertEquals(ServiceEnum.FLIGHT, result);
    }

    @Test
    void validate_whenValid_succeeds() throws Exception {
        FlightBookingClient.FlightBookingDTO bookingDTO = new FlightBookingClient.FlightBookingDTO();
        bookingDTO.setId(bookingId);
        bookingDTO.setFlightId("FL001");
        bookingDTO.setStatus(1);

        // Use reflection to create instance of private static class
        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient$FlightBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, bookingDTO);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertDoesNotThrow(() -> {
            flightBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });

        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void validate_whenInvalidUUID_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.validate("invalid-uuid", "USER1", authorization);
        });
    }

    @Test
    void validate_whenAuthorizationIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.validate(bookingId.toString(), "USER1", null);
        });
    }

    @Test
    void validate_whenAuthorizationIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.validate(bookingId.toString(), "USER1", "   ");
        });
    }

    @Test
    void validate_whenResponseNotSuccessful_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.NOT_FOUND);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });
    }

    @Test
    void validate_whenResponseBodyIsNull_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });
    }

    @Test
    void validate_whenDataIsNull_throwsIllegalArgumentException() throws Exception {
        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient$FlightBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, (Object) null);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });
    }

    @Test
    void validate_whenRestClientException_throwsIllegalArgumentException() {
        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });
    }

    @Test
    void getAllBookings_whenValid_returnsListOfBookings() throws Exception {
        FlightBookingClient.FlightBookingDTO booking1 = new FlightBookingClient.FlightBookingDTO();
        booking1.setId(UUID.randomUUID());
        booking1.setFlightId("FL001");
        booking1.setStatus(1);

        FlightBookingClient.FlightBookingDTO booking2 = new FlightBookingClient.FlightBookingDTO();
        booking2.setId(UUID.randomUUID());
        booking2.setFlightId("FL002");
        booking2.setStatus(1);

        List<FlightBookingClient.FlightBookingDTO> bookings = Arrays.asList(booking1, booking2);

        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient$FlightBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, bookings);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<FlightBookingClient.FlightBookingDTO> result = flightBookingClient.getAllBookings(authorization);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("FL001", result.get(0).getFlightId());
        assertEquals("FL002", result.get(1).getFlightId());
    }

    @Test
    void getAllBookings_whenAuthorizationIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.getAllBookings(null);
        });
    }

    @Test
    void getAllBookings_whenAuthorizationIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.getAllBookings("   ");
        });
    }

    @Test
    void getAllBookings_whenResponseNotSuccessful_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.getAllBookings(authorization);
        });
    }

    @Test
    void getAllBookings_whenResponseBodyIsNull_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.getAllBookings(authorization);
        });
    }

    @Test
    void getAllBookings_whenDataIsNull_throwsIllegalArgumentException() throws Exception {
        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient$FlightBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, (Object) null);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.getAllBookings(authorization);
        });
    }

    @Test
    void getAllBookings_whenRestClientException_throwsIllegalArgumentException() {
        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        assertThrows(IllegalArgumentException.class, () -> {
            flightBookingClient.getAllBookings(authorization);
        });
    }

    @Test
    void getAllBookings_whenEmptyList_returnsEmptyList() throws Exception {
        List<FlightBookingClient.FlightBookingDTO> emptyList = Collections.emptyList();

        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.FlightBookingClient$FlightBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, emptyList);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<FlightBookingClient.FlightBookingDTO> result = flightBookingClient.getAllBookings(authorization);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}

