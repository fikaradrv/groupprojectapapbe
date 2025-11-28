package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.booking.BookingValidator;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Orchestrator that delegates booking validation to the correct validator
 * implementation based on ServiceEnum.
 */
@Service
public class BookingValidationService {

    private final Map<ServiceEnum, BookingValidator> validatorsByService;

    public BookingValidationService(List<BookingValidator> validators) {
        this.validatorsByService = validators.stream()
                .collect(Collectors.toMap(BookingValidator::getSupportedService, v -> v));
    }

    public void validateBooking(ServiceEnum service,
                                String bookingId,
                                String userId,
                                String authorization) {
        BookingValidator validator = validatorsByService.get(service);
        if (validator == null) {
            throw new IllegalArgumentException(
                    "Service " + service + " is not supported yet for policy creation");
        }

        validator.validate(bookingId, userId, authorization);
    }
}


