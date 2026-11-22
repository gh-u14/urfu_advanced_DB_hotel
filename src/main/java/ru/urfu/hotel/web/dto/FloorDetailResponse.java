package ru.urfu.hotel.web.dto;

import java.util.List;

public record FloorDetailResponse(
        Long id,
        Integer number,
        String name,
        List<RoomResponse> rooms
) {
}
