package org.flight.backend.booking;

import org.flight.backend.booking.dto.*;
import org.flight.backend.booking.model.*;
import org.flight.backend.checkin.CheckInPolicy;
import org.flight.backend.flight.FlightMapper;
import org.flight.backend.flight.dto.FareRulesResponse;
import org.flight.backend.payment.Payment;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class BookingMapper {

    private final FlightMapper flightMapper;
    private final CheckInPolicy checkInPolicy;
    private final BookingRules bookingRules;

    public BookingMapper(FlightMapper flightMapper, CheckInPolicy checkInPolicy, BookingRules bookingRules) {
        this.flightMapper = flightMapper;
        this.checkInPolicy = checkInPolicy;
        this.bookingRules = bookingRules;
    }

    public BookingResponse toResponse(Booking booking, Payment payment) {
        return new BookingResponse(
                booking.getPnr(),
                booking.getStatus(),
                booking.getTripType(),
                booking.getCurrency(),
                booking.getCreatedAt(),
                booking.getStatus() == BookingStatus.HELD ? booking.getHoldExpiresAt() : null,
                booking.getConfirmedAt(),
                booking.getCancelledAt(),
                new ContactDetails(booking.getContactEmail(), booking.getContactPhoneCountryCode(), booking.getContactPhone()),
                booking.getSegments().stream().map(this::toSegment).toList(),
                booking.getPassengers().stream().map(this::toPassenger).toList(),
                booking.getBaseFareTotal(),
                booking.getTaxTotal(),
                booking.getSeatChargeTotal(),
                booking.getTotalAmount(),
                booking.getRefundAmount(),
                booking.getMilesEarned(),
                payment == null ? null : toPaymentSummary(payment),
                bookingRules.actionsFor(booking, Instant.now()));
    }

    public BookingListItem toListItem(Booking booking) {
        Passenger lead = booking.getPassengers().getFirst();
        return new BookingListItem(
                booking.getPnr(),
                booking.getStatus(),
                booking.getTripType(),
                booking.getCreatedAt(),
                booking.getPassengers().size(),
                lead.getTitle() + " " + lead.getFirstName() + " " + lead.getLastName(),
                booking.getTotalAmount(),
                booking.getCurrency(),
                booking.getSegments().stream().map(s -> flightMapper.toSummary(s.getFlight())).toList());
    }

    private SegmentResponse toSegment(BookingSegment segment) {
        return new SegmentResponse(
                segment.getId(),
                segment.getSequence(),
                segment.getDirection(),
                flightMapper.toSummary(segment.getFlight()),
                segment.getFareFamily(),
                segment.getFareFamily().getDisplayName(),
                segment.getFareFamily().getCabin(),
                segment.getBookingClass(),
                FareRulesResponse.from(segment.getFareFamily()),
                checkInPolicy.opensAt(segment.getFlight()),
                checkInPolicy.closesAt(segment.getFlight()));
    }

    private PassengerResponse toPassenger(Passenger passenger) {
        List<CouponResponse> coupons = passenger.getCoupons().stream()
                .map(c -> new CouponResponse(c.getSegment().getId(), c.getCouponNumber(), c.getBaseFare(), c.getTaxes(),
                        c.getSeatNumber(), c.getSeatType(), c.getSeatCharge(), c.getStatus(), c.getBoardingSequence()))
                .toList();
        return new PassengerResponse(
                passenger.getId(),
                passenger.getType(),
                passenger.getTitle(),
                passenger.getFirstName(),
                passenger.getLastName(),
                passenger.getDateOfBirth(),
                passenger.getGender(),
                passenger.getNationality(),
                maskDocument(passenger.getPassportNumber()),
                passenger.getPassportExpiry(),
                passenger.getFrequentFlyerNumber(),
                passenger.getMealPreference(),
                passenger.getSpecialAssistance(),
                passenger.getAccompanyingAdult() == null ? null : passenger.getAccompanyingAdult().getId(),
                passenger.getTicketNumber(),
                coupons);
    }

    private PaymentSummary toPaymentSummary(Payment payment) {
        return new PaymentSummary(payment.getMethod(), payment.getInstrument(), payment.getTransactionReference(),
                payment.getAmount(), payment.getStatus(), payment.getRefundedAmount(), payment.getCreatedAt());
    }

    private static String maskDocument(String number) {
        if (number == null || number.length() < 4) {
            return number;
        }
        return "•".repeat(number.length() - 3) + number.substring(number.length() - 3);
    }
}
