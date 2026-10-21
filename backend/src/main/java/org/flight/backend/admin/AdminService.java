package org.flight.backend.admin;

import org.flight.backend.admin.dto.AdminFlightRow;
import org.flight.backend.admin.dto.DashboardStats;
import org.flight.backend.admin.dto.UpdateFlightRequest;
import org.flight.backend.booking.BookingMapper;
import org.flight.backend.booking.BookingRepository;
import org.flight.backend.booking.dto.BookingListItem;
import org.flight.backend.booking.model.BookingStatus;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.common.exception.ResourceNotFoundException;
import org.flight.backend.config.AppProperties;
import org.flight.backend.flight.FlightMapper;
import org.flight.backend.flight.FlightRepository;
import org.flight.backend.flight.FlightStatusResolver;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightFare;
import org.flight.backend.flight.model.FlightStatus;
import org.flight.backend.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class AdminService {

    private static final Set<FlightStatus> SETTABLE_STATUSES =
            EnumSet.of(FlightStatus.SCHEDULED, FlightStatus.DELAYED, FlightStatus.CANCELLED);

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final FlightMapper flightMapper;
    private final FlightStatusResolver statusResolver;
    private final AppProperties properties;

    public AdminService(BookingRepository bookingRepository, FlightRepository flightRepository,
                        UserRepository userRepository, BookingMapper bookingMapper, FlightMapper flightMapper,
                        FlightStatusResolver statusResolver, AppProperties properties) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.userRepository = userRepository;
        this.bookingMapper = bookingMapper;
        this.flightMapper = flightMapper;
        this.statusResolver = statusResolver;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        return new DashboardStats(
                bookingRepository.count(),
                bookingRepository.countByStatus(BookingStatus.CONFIRMED),
                bookingRepository.countByStatus(BookingStatus.HELD),
                bookingRepository.countByStatus(BookingStatus.CANCELLED),
                bookingRepository.countByCreatedAtAfter(Instant.now().minus(Duration.ofHours(24))),
                bookingRepository.confirmedRevenue(),
                properties.airline().currency(),
                flightRepository.findByDepartureDateOrderByScheduledDeparture(LocalDate.now()).size(),
                userRepository.count());
    }

    @Transactional(readOnly = true)
    public List<AdminFlightRow> flights(LocalDate date) {
        return flightRepository.findByDepartureDateOrderByScheduledDeparture(date).stream()
                .map(this::toRow)
                .toList();
    }

    @Transactional
    public AdminFlightRow updateFlight(Long flightId, UpdateFlightRequest request) {
        Flight flight = flightRepository.findWithAirportsById(flightId)
                .orElseThrow(() -> ResourceNotFoundException.of("Flight", flightId));
        if (!SETTABLE_STATUSES.contains(request.status())) {
            throw new BusinessRuleException("INVALID_STATUS",
                    "Status can be set to Scheduled, Delayed or Cancelled; other states are derived from the schedule");
        }
        flight.setStatus(request.status());
        int delay = request.status() == FlightStatus.DELAYED && request.delayMinutes() != null ? request.delayMinutes() : 0;
        flight.setEstimatedDeparture(delay > 0 ? flight.getScheduledDeparture().plus(Duration.ofMinutes(delay)) : null);
        if (request.gate() != null && !request.gate().isBlank()) {
            flight.setDepartureGate(request.gate());
        }
        return toRow(flight);
    }

    @Transactional(readOnly = true)
    public Page<BookingListItem> bookings(BookingStatus status, String term, int page, int size) {
        String search = term == null || term.isBlank() ? null : term.trim();
        return bookingRepository.search(status, search, PageRequest.of(page, size)).map(bookingMapper::toListItem);
    }

    private AdminFlightRow toRow(Flight flight) {
        int capacity = flight.getAircraftType().layoutFor(CabinClass.ECONOMY).capacity()
                + flight.getAircraftType().layoutFor(CabinClass.BUSINESS).capacity();
        int available = flight.getFares().stream().mapToInt(FlightFare::getSeatsAvailable).sum();
        int sold = Math.max(0, capacity - available);
        int delay = (int) Duration.between(flight.getScheduledDeparture(), flight.getEffectiveDeparture()).toMinutes();
        return new AdminFlightRow(flightMapper.toSummary(flight), statusResolver.resolve(flight), Math.max(0, delay),
                capacity, sold, capacity == 0 ? 0 : Math.round(sold * 100f / capacity));
    }
}
