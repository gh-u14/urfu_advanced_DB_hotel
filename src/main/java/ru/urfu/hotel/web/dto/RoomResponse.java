package ru.urfu.hotel.web.dto;

import ru.urfu.hotel.entity.RoomType;

import java.math.BigDecimal;

public record RoomResponse(
        Long id,
        String number,
        RoomType roomType,
        BigDecimal pricePerNight,
        Integer capacity,
        Long floorId,
        Integer floorNumber
) {
}
