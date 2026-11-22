package ru.urfu.hotel.web.dto;

import ru.urfu.hotel.entity.BookingStatus;

import java.time.LocalDate;

public record BookingResponse(
        Long id,
        Long guestId,
        Long roomId,
        LocalDate checkIn,
        LocalDate checkOut,
        BookingStatus status
) {
}
