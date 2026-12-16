package com.example.travelcompanion.domain.reservation;
import org.junit.jupiter.api.Test;import java.time.*;import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class ReservationTest {
 @Test void rejectsEndBeforeStart(){assertThrows(IllegalArgumentException.class,()->Reservation.book(UUID.randomUUID(),"FLIGHT","Trip",null,null,null,OffsetDateTime.parse("2027-05-10T12:00:00Z"),OffsetDateTime.parse("2027-05-10T11:00:00Z"),null,null));}
 @Test void identifiesReservationScheduledOnDate(){var r=Reservation.book(UUID.randomUUID(),"HOTEL","Hotel",null,null,null,OffsetDateTime.parse("2027-05-10T15:00:00Z"),OffsetDateTime.parse("2027-05-12T10:00:00Z"),null,null);assertTrue(r.isScheduledOn(LocalDate.of(2027,5,11)));assertFalse(r.isScheduledOn(LocalDate.of(2027,5,13)));}
}
