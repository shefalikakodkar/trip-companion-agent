package com.example.travelcompanion.briefing;

import com.example.travelcompanion.domain.briefing.*;
import com.example.travelcompanion.domain.trip.Trip;
import com.example.travelcompanion.reservation.ReservationResponse;
import com.example.travelcompanion.reservation.ReservationService;
import com.example.travelcompanion.service.integration.DirectionsCapability;
import com.example.travelcompanion.service.integration.FlightStatusCapability;
import com.example.travelcompanion.service.integration.PlacesCapability;
import com.example.travelcompanion.service.integration.WeatherCapability;
import com.example.travelcompanion.trip.TripService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class BriefingService {
    private static final Pattern FLIGHT_NUMBER = Pattern.compile("\\b([A-Z]{2,3})\\s?(\\d{1,4})\\b", Pattern.CASE_INSENSITIVE);

    private final BriefingRepositoryPort briefings;
    private final TripService trips;
    private final ReservationService reservations;
    private final WeatherCapability weather;
    private final FlightStatusCapability flightStatus;
    private final PlacesCapability places;
    private final DirectionsCapability directions;

    public BriefingService(BriefingRepositoryPort briefings, TripService trips, ReservationService reservations,
                           WeatherCapability weather, FlightStatusCapability flightStatus,
                           PlacesCapability places, DirectionsCapability directions) {
        this.briefings = briefings;
        this.trips = trips;
        this.reservations = reservations;
        this.weather = weather;
        this.flightStatus = flightStatus;
        this.places = places;
        this.directions = directions;
    }

    @Transactional(readOnly = true)
    public BriefingResponse latest(UUID id) {
        trips.requireOwnedTrip(id);
        return briefings.findLatestByTripId(id).map(BriefingResponse::from).orElse(null);
    }

    @Transactional
    public BriefingResponse generatePlaceholder(UUID id, LocalDate date) {
        Trip trip = trips.requireOwnedTrip(id);
        List<ReservationResponse> items = reservations.findForTrip(id);
        StringBuilder content = new StringBuilder();
        content.append("Your travel briefing\n\nTrip: ").append(trip.name())
                .append("\nDestination: ").append(trip.destination().value())
                .append("\nDate: ").append(date).append("\n");

        content.append("\nWEATHER\n");
        LocalDate selectedForecastDate = trip.dates().includes(date) ? date : trip.dates().startDate();
        final LocalDate forecastDate = selectedForecastDate == null ? date : selectedForecastDate;
        if (forecastDate.isAfter(LocalDate.now().plusDays(16))) {
            content.append("- Forecasts are available closer to your departure date.\n");
        } else {
            append(content, () -> weather.forecast(trip.destination().value(), forecastDate));
        }

        content.append("\nFLIGHT STATUS\n");
        List<ReservationResponse> flights = items.stream()
                .filter(r -> r.reservationType() != null && r.reservationType().toLowerCase().contains("flight"))
                .toList();
        if (flights.isEmpty()) {
            content.append("- No flight reservations are currently associated with this trip.\n");
        } else {
            for (ReservationResponse flight : flights) {
                Matcher matcher = FLIGHT_NUMBER.matcher(value(flight.title()) + " " + value(flight.provider()));
                if (matcher.find()) {
                    String number = (matcher.group(1) + matcher.group(2)).toUpperCase();
                    LocalDate departureDate = flight.startsAt() == null ? date : flight.startsAt().toLocalDate();
                    append(content, () -> flightStatus.lookup(number, departureDate));
                } else {
                    content.append("- Flight reservation found, but its flight number could not be identified from the saved details.\n");
                }
            }
        }

        content.append("\nNEARBY PLACES\n");
        append(content, () -> places.searchNearby(trip.destination().value(), "restaurants"));
        append(content, () -> places.searchNearby(trip.destination().value(), "attractions"));

        content.append("\nDIRECTIONS\n");
        ReservationResponse hotel = items.stream()
                .filter(r -> r.reservationType() != null
                        && (r.reservationType().toLowerCase().contains("hotel")
                        || r.reservationType().toLowerCase().contains("lodging"))
                        && hasText(r.location())).findFirst().orElse(null);
        ReservationResponse arrival = flights.stream().filter(r -> hasText(r.location())).findFirst().orElse(null);
        if (hotel != null && arrival != null) {
            append(content, () -> directions.directions(arrival.location(), hotel.location(), "driving"));
        } else {
            content.append("- Add an airport and hotel address to your reservation details to include a driving route here. You can also ask me for directions in chat.\n");
        }

        content.append("\nRESERVATIONS\n");
        if (items.isEmpty()) {
            content.append("- No reservations have been imported yet.\n");
        } else {
            items.forEach(r -> content.append("- ").append(r.reservationType()).append(": ")
                    .append(r.title()).append(" — ").append(r.startsAt()).append("\n"));
        }

        Briefing briefing = Briefing.createPlaceholder(id, date, content.toString());
        briefing.markReady();
        return BriefingResponse.from(briefings.save(briefing));
    }

    private void append(StringBuilder content, java.util.function.Supplier<String> lookup) {
        try {
            content.append("- ").append(lookup.get()).append("\n");
        } catch (RuntimeException exception) {
            content.append("- This information is temporarily unavailable. Please try again later.\n");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }
}
