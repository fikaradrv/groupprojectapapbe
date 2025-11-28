package apap.ti._5.Insurance_2306203873_be.booking;

import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;

/**
 * Generic contract for validating bookings from different external services
 * (Flight, Accommodation, Rental, Tour Package, etc) before creating a Policy.
 */
public interface BookingValidator {

    /**
     * Service type that this validator is responsible for.
     */
    ServiceEnum getSupportedService();

    /**
     * Validate that the given bookingId is valid for the given user and
     * accessible using the provided authorization token.
     *
     * @param bookingIdString booking ID in String form (typically UUID)
     * @param userId          user ID as String (may be ignored by some services for now)
     * @param authorization   Authorization header (Bearer token, API key, etc.)
     */
    void validate(String bookingIdString, String userId, String authorization);
}


