package com.example.booking_service.booking;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

public class BookingDtos {

    @Getter @Setter
    public static class CreateBookingRequest {
        @NotNull private Long roomId;

        @NotNull private String date;   // "2026-01-22"
        @NotNull private String start;  // "09:00"
        @NotNull private String end;    // "10:30"

        private String purpose;
    }

    @Getter @Setter
    public static class UpdateBookingStatusRequest {
        @NotNull private BookingStatus status;
    }

    @Getter @Setter
    public static class BookingResponse {
        private Long id;

        private Long roomId;
        private Long userId;

        private String name;
        private String email;
        private String phone;

        private String purpose;
        private String date;
        private String time;
        private BookingStatus status;

        private Instant createdAt;
        private Instant updatedAt;
    }
}
