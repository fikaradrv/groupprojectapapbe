package apap.ti._5.Insurance_2306203873_be.restclient;

import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.restdto.response.auth.ValidateTokenResponseDTO;
import apap.ti._5.Insurance_2306203873_be.security.JwtValidationService;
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
public class AccommodationBookingClientTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private JwtValidationService jwtValidationService;

    @InjectMocks
    private AccommodationBookingClient accommodationBookingClient;

    private String authorization;
    private UUID bookingId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(accommodationBookingClient, "accommodationServiceBaseUrl", "http://localhost:8084");
        authorization = "Bearer test-token";
        bookingId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }

    @Test
    void getSupportedService_returnsAccommodation() {
        ServiceEnum result = accommodationBookingClient.getSupportedService();
        assertEquals(ServiceEnum.ACCOMMODATION, result);
    }

    @Test
    void validate_whenValid_succeeds() throws Exception {
        AccommodationBookingClient.AccommodationBookingDTO bookingDTO =
                new AccommodationBookingClient.AccommodationBookingDTO();
        bookingDTO.setBookingID(bookingId.toString());
        bookingDTO.setStatus(1);
        bookingDTO.setStatusName("CONFIRMED");

        // Use reflection to create instance of private static class
        Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient$AccommodationBaseResponse");
        Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
        baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
        baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, bookingDTO);

        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertDoesNotThrow(() -> {
            accommodationBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });

        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    }

    @Test
    void validate_whenInvalidUUID_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            accommodationBookingClient.validate("invalid-uuid", "USER1", authorization);
        });
    }

    @Test
    void validate_whenAuthorizationIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            accommodationBookingClient.validate(bookingId.toString(), "USER1", null);
        });
    }

    @Test
    void validate_whenAuthorizationIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            accommodationBookingClient.validate(bookingId.toString(), "USER1", "   ");
        });
    }

    @Test
    void validate_whenResponseNotSuccessful_throwsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.NOT_FOUND);

        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        assertThrows(IllegalArgumentException.class, () -> {
            accommodationBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });
    }

    @Test
    void validate_whenRestClientException_throwsIllegalArgumentException() {
        when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        assertThrows(IllegalArgumentException.class, () -> {
            accommodationBookingClient.validate(bookingId.toString(), "USER1", authorization);
        });
    }

    // @Test
    // void getAllBookings_whenValid_returnsListOfBookings() throws Exception {
    //     ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
    //     tokenData.setId(userId);

    //     AccommodationBookingClient.AccommodationBookingDTO booking1 =
    //             new AccommodationBookingClient.AccommodationBookingDTO();
    //     booking1.setBookingID(UUID.randomUUID().toString());
    //     booking1.setStatus(1);

    //     AccommodationBookingClient.AccommodationBookingDTO booking2 =
    //             new AccommodationBookingClient.AccommodationBookingDTO();
    //     booking2.setBookingID(UUID.randomUUID().toString());
    //     booking2.setStatus(1);

    //     List<AccommodationBookingClient.AccommodationBookingDTO> bookings = Arrays.asList(booking1, booking2);

    //     Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient$AccommodationBaseResponse");
    //     Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
    //     baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
    //     baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, bookings);

    //     @SuppressWarnings("unchecked")
    //     ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

    //     when(jwtValidationService.validateToken("test-token")).thenReturn(tokenData);
    //     when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
    //             .thenReturn(responseEntity);

    //     List<AccommodationBookingClient.AccommodationBookingDTO> result = 
    //             accommodationBookingClient.getAllBookings(authorization);

    //     assertNotNull(result);
    //     assertEquals(2, result.size());
    //     verify(jwtValidationService, times(1)).validateToken("test-token");
    //     verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    // }

    @Test
    void getAllBookings_whenAuthorizationIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            accommodationBookingClient.getAllBookings(null);
        });
    }

    @Test
    void getAllBookings_whenAuthorizationIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            accommodationBookingClient.getAllBookings("   ");
        });
    }

    // @Test
    // void getAllBookings_whenTokenValidationFails_throwsIllegalArgumentException() {
    //     when(jwtValidationService.validateToken("test-token")).thenReturn(null);

    //     IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
    //         accommodationBookingClient.getAllBookings(authorization);
    //     });
        
    //     assertTrue(exception.getMessage().contains("Failed to extract user ID from JWT token"));
    //     verify(jwtValidationService, times(1)).validateToken("test-token");
    // }

    // @Test
    // void getAllBookings_whenTokenDataIdIsNull_throwsIllegalArgumentException() {
    //     ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
    //     tokenData.setId(null);

    //     when(jwtValidationService.validateToken("test-token")).thenReturn(tokenData);

    //     IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
    //         accommodationBookingClient.getAllBookings(authorization);
    //     });
        
    //     assertTrue(exception.getMessage().contains("Failed to extract user ID from JWT token"));
    //     verify(jwtValidationService, times(1)).validateToken("test-token");
    // }
}

    // @Test
    // void getAllBookings_whenAuthorizationWithoutBearer_extractsToken() throws Exception {
    //     ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
    //     tokenData.setId(userId);

    //     List<AccommodationBookingClient.AccommodationBookingDTO> bookings = Collections.emptyList();

    //     Class<?> baseResponseClass = Class.forName("apap.ti._5.Insurance_2306203873_be.restclient.AccommodationBookingClient$AccommodationBaseResponse");
    //     Object baseResponse = baseResponseClass.getDeclaredConstructor().newInstance();
    //     baseResponseClass.getMethod("setStatus", Integer.class).invoke(baseResponse, 200);
    //     baseResponseClass.getMethod("setData", Object.class).invoke(baseResponse, bookings);

    //     @SuppressWarnings("unchecked")
    //     ResponseEntity<Object> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);

    //     // When authorization doesn't start with "Bearer ", token is used directly
    //     when(jwtValidationService.validateToken("direct-token")).thenReturn(tokenData);
    //     when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
    //             .thenReturn(responseEntity);

    //     List<AccommodationBookingClient.AccommodationBookingDTO> result = 
    //             accommodationBookingClient.getAllBookings("direct-token");

    //     assertNotNull(result);
    //     assertTrue(result.isEmpty());
    //     verify(jwtValidationService, times(1)).validateToken("direct-token");
    //     verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
    // }

//     @Test
//     void getAllBookings_whenResponseNotSuccessful_throwsIllegalArgumentException() {
//         ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
//         tokenData.setId(userId);

//         @SuppressWarnings("unchecked")
//         ResponseEntity<Object> responseEntity = new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);

//         when(jwtValidationService.validateToken("test-token")).thenReturn(tokenData);
//         when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
//                 .thenReturn(responseEntity);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             accommodationBookingClient.getAllBookings(authorization);
//         });
        
//         assertTrue(exception.getMessage().contains("Failed to fetch bookings from accommodation service"));
//         verify(jwtValidationService, times(1)).validateToken("test-token");
//         verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
//     }

//     @Test
//     void getAllBookings_whenRestClientException_throwsIllegalArgumentException() {
//         ValidateTokenResponseDTO tokenData = new ValidateTokenResponseDTO();
//         tokenData.setId(userId);

//         when(jwtValidationService.validateToken("test-token")).thenReturn(tokenData);
//         when(restTemplate.exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class)))
//                 .thenThrow(new RestClientException("Connection error"));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             accommodationBookingClient.getAllBookings(authorization);
//         });
        
//         assertTrue(exception.getMessage().contains("Failed to fetch bookings from accommodation service"));
//         assertTrue(exception.getMessage().contains("Connection error"));
//         verify(jwtValidationService, times(1)).validateToken("test-token");
//         verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(org.springframework.core.ParameterizedTypeReference.class));
//     }
// }

