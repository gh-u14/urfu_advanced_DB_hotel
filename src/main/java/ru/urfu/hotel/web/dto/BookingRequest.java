package ru.urfu.hotel.web.dto;

import jakarta.validation.constraints.NotNull;
import ru.urfu.hotel.entity.BookingStatus;

import java.time.LocalDate;

public record BookingRequest(
        @NotNull Long guestId,
        @NotNull Long roomId,
        @NotNull LocalDate checkIn,
        @NotNull LocalDate checkOut,
        BookingStatus status
) {
}
