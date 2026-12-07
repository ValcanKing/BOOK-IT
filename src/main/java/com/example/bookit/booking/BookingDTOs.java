package com.example.bookit.booking;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.checkerframework.checker.index.qual.Positive;

public final class BookingDTOs {
    private BookingDTOs(){}
        public record CreateBookingRequest(
            @NotNull Long spaceId,
            @NotNull OffsetDateTime start,
            @NotNull OffsetDateTime end,
            @NotBlank @Size(max = 200) String title,
            @Positive @Max(1000) Integer attendees) {

            public int attendeesOrDefault() {
                return attendees == null ? 1 : attendees;
            }
    }
    public record BookingResponse(Long id, Long spaceId, String spaceName, String title, int attendees,
                                  OffsetDateTime start, OffsetDateTime end, BookingStatus bookingStatus) {

        public static BookingResponse from(Booking booking, ZoneId zone) {
            return new BookingResponse(
                booking.getId(),
                booking.getSpace().getId(),
                booking.getSpace().getName(),
                booking.getTitle(),
                booking.getAttendees(),
                booking.getStartTime().atZone(zone).toOffsetDateTime(),
                booking.getEndTime().atZone(zone).toOffsetDateTime(),
                booking.getStatus());
        }
    }
    public record TimeRange(OffsetDateTime start,OffsetDateTime end){}

    public record AvailabilityResponse(Long spaceId,String spaceName,LocalDate date, String timeZone,List<TimeRange> booked){}
    
}
