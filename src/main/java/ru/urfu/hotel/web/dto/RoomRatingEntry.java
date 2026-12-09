package ru.urfu.hotel.web.dto;

public record RoomRatingEntry(
        Long roomId,
        String number,
        double pricePerNight
) {
}
