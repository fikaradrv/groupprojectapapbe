package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.booking.BookingValidator;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingValidationServiceTest {

    @Mock
    private BookingValidator flightValidator;

    @Mock
    private BookingValidator accommodationValidator;

    @Mock
    private BookingValidator vehicleRentalValidator;

    private BookingValidationService service;

    @BeforeEach
    void setUp() {
        when(flightValidator.getSupportedService()).thenReturn(ServiceEnum.FLIGHT);
        when(accommodationValidator.getSupportedService()).thenReturn(ServiceEnum.ACCOMMODATION);
        when(vehicleRentalValidator.getSupportedService()).thenReturn(ServiceEnum.RENTALS);

        List<BookingValidator> validators = Arrays.asList(
                flightValidator,
                accommodationValidator,
                vehicleRentalValidator
        );

        service = new BookingValidationService(validators);
    }

    @Test
    void validateBooking_withFlightService_callsFlightValidator() {
        String bookingId = "BOOK1";
        String userId = "USER1";
        String authorization = "Bearer token";

        service.validateBooking(ServiceEnum.FLIGHT, bookingId, userId, authorization);

        verify(flightValidator).validate(bookingId, userId, authorization);
        verify(accommodationValidator, never()).validate(any(), any(), any());
        verify(vehicleRentalValidator, never()).validate(any(), any(), any());
    }

    @Test
    void validateBooking_withAccommodationService_callsAccommodationValidator() {
        String bookingId = "BOOK1";
        String userId = "USER1";
        String authorization = "Bearer token";

        service.validateBooking(ServiceEnum.ACCOMMODATION, bookingId, userId, authorization);

        verify(accommodationValidator).validate(bookingId, userId, authorization);
        verify(flightValidator, never()).validate(any(), any(), any());
        verify(vehicleRentalValidator, never()).validate(any(), any(), any());
    }

    @Test
    void validateBooking_withRentalsService_callsVehicleRentalValidator() {
        String bookingId = "BOOK1";
        String userId = "USER1";
        String authorization = "Bearer token";

        service.validateBooking(ServiceEnum.RENTALS, bookingId, userId, authorization);

        verify(vehicleRentalValidator).validate(bookingId, userId, authorization);
        verify(flightValidator, never()).validate(any(), any(), any());
        verify(accommodationValidator, never()).validate(any(), any(), any());
    }

    @Test
    void validateBooking_withUnsupportedService_throwsException() {
        String bookingId = "BOOK1";
        String userId = "USER1";
        String authorization = "Bearer token";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.validateBooking(ServiceEnum.TOUR_PACKAGE, bookingId, userId, authorization)
        );

        assertTrue(exception.getMessage().contains("not supported"));
        verify(flightValidator, never()).validate(any(), any(), any());
        verify(accommodationValidator, never()).validate(any(), any(), any());
        verify(vehicleRentalValidator, never()).validate(any(), any(), any());
    }

    @Test
    void validateBooking_whenValidatorThrowsException_propagatesException() {
        String bookingId = "BOOK1";
        String userId = "USER1";
        String authorization = "Bearer token";

        doThrow(new IllegalArgumentException("Booking not found"))
                .when(flightValidator).validate(bookingId, userId, authorization);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.validateBooking(ServiceEnum.FLIGHT, bookingId, userId, authorization)
        );

        assertEquals("Booking not found", exception.getMessage());
    }
}

