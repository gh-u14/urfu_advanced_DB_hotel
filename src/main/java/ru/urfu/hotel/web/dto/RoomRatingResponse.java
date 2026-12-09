package ru.urfu.hotel.web.dto;

public record RoomRatingResponse(
        Long roomId,
        String number,
        double pricePerNight,
        Long rank
) {
}
